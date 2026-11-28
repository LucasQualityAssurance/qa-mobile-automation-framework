package testes;

import base.TesteBase;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.TelaEdicaoTarefa;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tudo o que pode acontecer com uma tarefa depois de criada: edição, descarte de alterações,
 * conclusão, reabertura e exclusão.
 * <p>
 * Telas percorridas: lista de tarefas → edição de tarefa (com o diálogo de descarte) →
 * painel de ordenação ("Mostrar tarefas concluídas") → busca.
 * <p>
 * O título passa por três versões ({@code TITULO_ORIGINAL}, {@code TITULO_RASCUNHO} e
 * {@code TITULO_FINAL}) para provar qual alteração foi gravada e qual foi descartada.
 *
 * <h2>Como ler este teste</h2>
 * <ul>
 *   <li>A etapa "Pré-condição" cria a tarefa usada no restante do fluxo; as etapas numeradas são
 *       os comportamentos validados. Cada etapa faz a ação e logo depois confere o resultado.</li>
 *   <li>Cada etapa vira um passo no relatório Allure, com o screenshot e o log do que foi feito.</li>
 *   <li>{@code .as("...")} antes de uma validação dá um nome a ela: se falhar, essa frase aparece
 *       na mensagem de erro, explicando o que era esperado.</li>
 *   <li>As variáveis {@code lista} e {@code edicao} guardam a tela atual do app e são atualizadas
 *       quando uma ação muda de tela (ex.: {@code lista = edicao...descartarAlteracoes();}).</li>
 *   <li>A última etapa exclui a tarefa: o próprio fluxo termina limpando a massa criada.</li>
 * </ul>
 */
// @Feature agrupa o teste no relatório Allure; @DisplayName é o nome exibido no lugar da classe.
@Feature("Ciclo de vida da tarefa")
@DisplayName("Ciclo de vida da tarefa")
class CicloVidaTarefaTest extends TesteBase {

    /** Título com que a tarefa é criada. */
    private static final String TITULO_ORIGINAL = "Corrigir bug no login";
    /** Alteração que será descartada: nunca deve chegar à lista. */
    private static final String TITULO_RASCUNHO = "Corrigir bug no login do app";
    /** Alteração que será salva. */
    private static final String TITULO_FINAL = "Corrigir bug no login e publicar hotfix";
    /** Cabeçalho do grupo em que o app mostra as tarefas concluídas. */
    private static final String GRUPO_CONCLUIDAS = "Concluída";

    /** Tela de edição aberta nas etapas 1 e 2. Fica num campo porque passa de uma etapa à outra. */
    private TelaEdicaoTarefa edicao;

    // @Severity: importância no relatório Allure. @Description: objetivo exibido na aba do teste.
    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Editar, concluir, reabrir e excluir uma tarefa")
    @Description("""
            Percorre o ciclo de vida completo de uma tarefa: edição com as opções de
            continuar editando e descartar, gravação do novo título, conclusão (com e sem
            exibição das concluídas), reabertura e exclusão definitiva.""")
    void percorrerCicloDeVidaDaTarefa() {
        // A variável "lista" já chega posicionada em "Minhas tarefas" (preparada pelo TesteBase).
        etapa("Pré-condição: cadastrar a tarefa \"" + TITULO_ORIGINAL + "\"", () -> {
            // criarTarefa é um atalho: abre o formulário, digita o título e salva
            lista.criarTarefa(TITULO_ORIGINAL);
            assertThat(lista.exibeTarefa(TITULO_ORIGINAL)).isTrue();
        });

        // Voltar com alterações não salvas faz o app perguntar se quer descartá-las.
        etapa("1. Alterar o título, voltar e escolher \"Continuar editando\"", () -> {
            // Chamadas encadeadas: cada método devolve a tela seguinte, já carregada
            edicao = lista.abrirTarefa(TITULO_ORIGINAL).informarTitulo(TITULO_RASCUNHO).voltarDaEdicao();
            assertThat(edicao.exibeDialogoDescarte()).as("Diálogo de descarte exibido").isTrue();
            edicao.continuarEditando();
            assertThat(edicao.obterTitulo()).as("Alteração mantida na edição").isEqualTo(TITULO_RASCUNHO);
        });

        etapa("2. Voltar novamente e descartar as alterações", () -> {
            lista = edicao.voltarDaEdicao().descartarAlteracoes();
            assertThat(lista.exibeTarefa(TITULO_ORIGINAL)).as("Título original mantido").isTrue();
            assertThat(lista.obterTitulosDasTarefas()).doesNotContain(TITULO_RASCUNHO);
        });

        etapa("3. Editar e salvar o novo título \"" + TITULO_FINAL + "\"", () -> {
            lista = lista.abrirTarefa(TITULO_ORIGINAL).informarTitulo(TITULO_FINAL).salvar();
            assertThat(lista.obterTitulosDasTarefas()).contains(TITULO_FINAL).doesNotContain(TITULO_ORIGINAL);
        });

        // As etapas 4 e 5 validam a conclusão nos dois modos da opção "Mostrar tarefas concluídas".
        etapa("4. Ocultar as concluídas e concluir a tarefa: ela sai da lista", () -> {
            lista.abrirOrdenacao().definirMostrarConcluidas(false).fechar();
            lista.alternarConclusao(TITULO_FINAL);
            // O app remove a tarefa com animação: espera ela sumir antes de ler a lista
            lista.aguardarTarefaSumir(TITULO_FINAL);
            assertThat(lista.obterTitulosDasTarefas()).doesNotContain(TITULO_FINAL);
        });

        etapa("5. Exibir as concluídas: a tarefa aparece no grupo \"" + GRUPO_CONCLUIDAS + "\"", () -> {
            lista.abrirOrdenacao().definirMostrarConcluidas(true).fechar();
            // O grupo "Concluída" aparece recolhido: é preciso expandi-lo para ver as tarefas
            lista.expandirGrupo(GRUPO_CONCLUIDAS);
            assertThat(lista.obterGrupoDaTarefa(TITULO_FINAL)).hasValue(GRUPO_CONCLUIDAS);
        });

        etapa("6. Reabrir a tarefa: ela volta a ficar ativa", () -> {
            // O mesmo toque no círculo que conclui também reabre uma tarefa concluída
            lista.alternarConclusao(TITULO_FINAL);
            assertThat(lista.obterGrupoDaTarefa(TITULO_FINAL)).hasValue("Sem data de vencimento");
        });

        // Exclusão é também a limpeza da massa: depois dela não sobra nada deste teste no app.
        etapa("7. Excluir a tarefa: ela não aparece na lista nem na busca", () -> {
            lista = lista.abrirTarefa(TITULO_FINAL).excluir();
            assertThat(lista.obterTitulosDasTarefas()).doesNotContain(TITULO_FINAL);
            // A busca confirma que a tarefa foi excluída de fato, e não só ocultada da lista
            lista.buscar(TITULO_FINAL);
            assertThat(lista.estaVazia()).as("Busca sem resultados").isTrue();
            lista.fecharBusca();
        });
    }
}

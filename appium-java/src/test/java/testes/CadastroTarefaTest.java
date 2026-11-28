package testes;

import base.TesteBase;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.Prioridade;
import pages.TelaEdicaoTarefa;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cadastro completo de uma tarefa, do formulário até a conferência em cada lugar onde ela deve
 * aparecer.
 * <p>
 * Telas percorridas: lista de tarefas → menu lateral → nova lista → edição de tarefa (seletor de
 * data e seletor de lista) → filtros "Hoje" e "Projetos de TI".
 * <p>
 * Marcado como {@code smoke}: roda também em {@code mvn test -Psmoke}. A lista "Projetos de TI"
 * criada aqui não é excluída ao final, só a tarefa. Ela some na próxima execução, porque os
 * dados do app são limpos no início de cada suíte.
 *
 * <h2>Como ler este teste</h2>
 * <ul>
 *   <li>O teste é um único fluxo dividido em etapas numeradas. Cada {@code etapa("...", () -> {...})}
 *       faz uma ação no app e logo em seguida valida o resultado com {@code assertThat}.</li>
 *   <li>Cada etapa vira um passo no relatório Allure, com o screenshot da tela e o log do que foi
 *       feito. No terminal ela aparece como {@code [ETAPA] N. descrição}.</li>
 *   <li>Se uma etapa falha, as seguintes não rodam. Por isso a limpeza (etapa 14) só acontece
 *       quando o fluxo chega até o fim.</li>
 *   <li>As variáveis {@code lista} e {@code edicao} guardam a tela em que o app está. Quando uma
 *       ação leva a outra tela, o método devolve essa nova tela, e a variável é atualizada
 *       (ex.: {@code lista = edicao.salvar();}).</li>
 *   <li>Nenhum localizador aparece aqui: tudo o que toca no app está nas classes do pacote
 *       {@code pages}, como {@link TelaEdicaoTarefa}.</li>
 * </ul>
 */
// @Feature agrupa o teste no relatório Allure (aba "Behaviors"); @DisplayName é o nome
// exibido no IntelliJ, no terminal e no relatório, no lugar do nome da classe.
@Feature("Cadastro de tarefa")
@DisplayName("Cadastro de tarefa")
class CadastroTarefaTest extends TesteBase {

    // Massa de teste: textos fixos para que as validações saibam exatamente o que procurar.
    private static final String TAREFA = "Configurar pipeline de CI/CD";
    private static final String SUBTAREFA = "Criar workflow no GitHub Actions";
    private static final String LISTA_PROJETO = "Projetos de TI";

    /** Tela de edição aberta durante o fluxo. Fica num campo porque é usada por várias etapas. */
    private TelaEdicaoTarefa edicao;

    // @Tag("smoke"): incluído na suíte rápida (mvn test -Psmoke).
    // @Severity: importância no relatório Allure; BLOCKER indica que, se falhar, o app não serve.
    // @Description: texto exibido na aba do teste no Allure, explicando o objetivo.
    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Cadastrar tarefa completa com vencimento, prioridade, lista e subtarefa")
    @Description("""
            Fluxo ponta a ponta do cadastro de uma tarefa: cria a lista do projeto, preenche
            todos os dados principais do formulário e valida que a tarefa aparece corretamente
            na lista principal, no filtro "Hoje", na lista do projeto e que os dados
            permanecem gravados ao reabri-la. Ao final, remove a massa criada.""")
    void cadastrarTarefaCompleta() {
        // A variável "lista" já chega posicionada em "Minhas tarefas" (preparada pelo TesteBase).
        etapa("1. Validar a tela inicial \"Minhas tarefas\"", () ->
                assertThat(lista.obterTituloDaTela()).isEqualTo("Minhas tarefas"));

        // A lista do projeto precisa existir antes, para poder ser escolhida na etapa 7.
        etapa("2. Criar a lista \"" + LISTA_PROJETO + "\" pelo menu lateral", () -> {
            lista.abrirMenuLateral().criarLista(LISTA_PROJETO);
            // Depois de criada, o app abre a lista nova: volta para "Minhas tarefas"
            lista = lista.abrirMenuLateral().selecionar("Minhas tarefas");
            assertThat(lista.obterTituloDaTela()).isEqualTo("Minhas tarefas");
        });

        // Daqui até a etapa 8 o app fica na tela de edição: as ações usam a variável "edicao".
        etapa("3. Abrir o formulário de nova tarefa", () -> {
            edicao = lista.tocarEmNovaTarefa();
            assertThat(edicao.estaAberta()).isTrue();
        });

        etapa("4. Informar o título \"" + TAREFA + "\"", () -> {
            edicao.informarTitulo(TAREFA);
            assertThat(edicao.obterTitulo()).isEqualTo(TAREFA);
        });

        etapa("5. Definir o vencimento para hoje", () -> {
            edicao.definirVencimentoHoje();
            assertThat(edicao.obterTextoVencimento()).isEqualTo("Hoje");
        });

        etapa("6. Definir a prioridade alta", () -> {
            edicao.definirPrioridade(Prioridade.ALTA);
            assertThat(edicao.obterPrioridadeSelecionada()).isEqualTo(Prioridade.ALTA);
        });

        // As etapas 7 e 8 não têm validação própria: o resultado delas só aparece depois de
        // salvar, e é conferido nas etapas 10 (subtarefa) e 12 (lista do projeto).
        etapa("7. Associar a tarefa à lista \"" + LISTA_PROJETO + "\"", () ->
                edicao.selecionarLista(LISTA_PROJETO));

        etapa("8. Adicionar a subtarefa \"" + SUBTAREFA + "\"", () ->
                edicao.adicionarSubtarefa(SUBTAREFA));

        // Salvar fecha a tela de edição e devolve a lista: a variável "lista" é atualizada.
        etapa("9. Salvar a tarefa", () -> {
            lista = edicao.salvar();
            assertThat(lista.obterTituloDaTela()).isEqualTo("Minhas tarefas");
        });

        etapa("10. Validar a tarefa e a subtarefa na lista principal", () -> {
            // containsSubsequence: as duas aparecem nesta ordem (a subtarefa logo abaixo da tarefa)
            assertThat(lista.obterTitulosDasTarefas()).containsSubsequence(TAREFA, SUBTAREFA);
            assertThat(lista.obterGrupoDaTarefa(TAREFA)).hasValue("Vencimento hoje");
            assertThat(lista.obterRecuoDaTarefa(SUBTAREFA))
                    .as("Subtarefa exibida com recuo sob a tarefa pai")
                    .isGreaterThan(lista.obterRecuoDaTarefa(TAREFA));
        });

        etapa("11. Validar a tarefa no filtro \"Hoje\"", () -> {
            lista = lista.abrirMenuLateral().selecionar("Hoje");
            assertThat(lista.obterTituloDaTela()).isEqualTo("Hoje");
            assertThat(lista.exibeTarefa(TAREFA)).isTrue();
        });

        etapa("12. Validar a tarefa na lista \"" + LISTA_PROJETO + "\"", () -> {
            lista = lista.abrirMenuLateral().selecionar(LISTA_PROJETO);
            assertThat(lista.obterTituloDaTela()).isEqualTo(LISTA_PROJETO);
            assertThat(lista.exibeTarefa(TAREFA)).isTrue();
        });

        // Reabrir prova que os dados foram gravados, e não apenas exibidos durante o cadastro.
        etapa("13. Reabrir a tarefa e validar os dados gravados", () -> {
            edicao = lista.abrirTarefa(TAREFA);
            assertThat(edicao.obterTitulo()).isEqualTo(TAREFA);
            assertThat(edicao.obterTextoVencimento()).isEqualTo("Hoje");
            assertThat(edicao.obterPrioridadeSelecionada()).isEqualTo(Prioridade.ALTA);
        });

        // Limpeza: remove o que o teste criou, para não interferir nos próximos testes.
        // Excluir a tarefa pai remove junto a subtarefa.
        etapa("14. Excluir a tarefa criada (limpeza da massa)", () -> {
            lista = edicao.excluir();
            assertThat(lista.obterTitulosDasTarefas()).doesNotContain(TAREFA, SUBTAREFA);
        });
    }
}

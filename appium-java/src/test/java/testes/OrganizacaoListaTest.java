package testes;

import base.TesteBase;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.PainelOrdenacao;
import pages.Prioridade;

import java.text.Collator;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Recursos de organização da lista: busca, ordenação e agrupamento por vencimento.
 * <p>
 * Telas percorridas: lista de tarefas (busca) → painel de ordenação → edição de tarefa
 * (prioridade e seletor de data).
 * <p>
 * A massa foi escolhida para que cada ordenação dê um resultado diferente e previsível:
 * duas tarefas começam com "Revisar" (para a busca) e cada uma tem uma prioridade distinta.
 * As validações de ordem consideram apenas as tarefas deste teste, ignorando outras que
 * existam no aparelho.
 *
 * <h2>Como ler este teste</h2>
 * <ul>
 *   <li>A etapa "Pré-condição" cadastra a massa; as etapas numeradas validam busca, ordenação e
 *       agrupamento; a última etapa exclui tudo o que foi criado.</li>
 *   <li>Cada etapa vira um passo no relatório Allure, com o screenshot e o log do que foi feito.</li>
 *   <li>Ordem esperada nas etapas 3 e 4, só com as tarefas deste teste:
 *       <pre>
 *       Por título:     Aplicar patch... → Revisar documentação... → Revisar pull request...
 *       Por prioridade: Aplicar patch (alta) → Revisar documentação (média) → Revisar pull request (baixa)
 *       </pre>
 *       As duas ordens coincidem por escolha da massa, mas são validadas separadamente: cada
 *       etapa aplica a sua ordenação no app antes de conferir.</li>
 *   <li>A ordenação escolhida fica gravada no app e vale para os testes seguintes.</li>
 * </ul>
 */
// @Feature agrupa o teste no relatório Allure; @DisplayName é o nome exibido no lugar da classe.
@Feature("Organização da lista")
@DisplayName("Organização da lista")
class OrganizacaoListaTest extends TesteBase {

    // Prioridades: REVISAR_PR baixa, APLICAR_PATCH alta, REVISAR_DOC média; CERTIFICADO vence ontem.
    private static final String REVISAR_PR = "Revisar pull request da API";
    private static final String APLICAR_PATCH = "Aplicar patch de segurança";
    private static final String REVISAR_DOC = "Revisar documentação técnica";
    private static final String CERTIFICADO = "Renovar certificado SSL";
    /** Tarefas usadas nas validações de busca e ordem (o CERTIFICADO entra só na etapa 5). */
    private static final List<String> TAREFAS_DO_TESTE = List.of(REVISAR_PR, APLICAR_PATCH, REVISAR_DOC);

    // @Severity: importância no relatório Allure. @Description: objetivo exibido na aba do teste.
    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Buscar, ordenar e identificar tarefas atrasadas")
    @Description("""
            Com tarefas de prioridades diferentes cadastradas, valida a busca por termo
            existente e inexistente, a ordenação por título e por prioridade e o agrupamento
            das tarefas vencidas como "Atrasado". Ao final, remove a massa criada.""")
    void organizarListaDeTarefas() {
        // A variável "lista" já chega posicionada em "Minhas tarefas" (preparada pelo TesteBase).
        // Cada linha abre o formulário, preenche e salva; salvar() devolve a lista de novo.
        etapa("Pré-condição: cadastrar tarefas com prioridades diferentes", () -> {
            lista.tocarEmNovaTarefa().informarTitulo(REVISAR_PR).definirPrioridade(Prioridade.BAIXA).salvar();
            lista.tocarEmNovaTarefa().informarTitulo(APLICAR_PATCH).definirPrioridade(Prioridade.ALTA).salvar();
            lista.tocarEmNovaTarefa().informarTitulo(REVISAR_DOC).definirPrioridade(Prioridade.MEDIA).salvar();
            assertThat(lista.obterTitulosDasTarefas()).containsAll(TAREFAS_DO_TESTE);
        });

        etapa("1. Buscar por \"Revisar\": somente as tarefas correspondentes", () -> {
            lista.buscar("Revisar");
            // Só as duas que contêm "Revisar", em qualquer ordem, e nenhuma outra
            assertThat(lista.obterTitulosDasTarefas()).containsExactlyInAnyOrder(REVISAR_PR, REVISAR_DOC);
            // Fecha a busca ao final da etapa, para a próxima começar da lista completa
            lista.fecharBusca();
        });

        etapa("2. Buscar por termo inexistente: lista vazia", () -> {
            // Faker gera 12 letras aleatórias: um termo que certamente não existe no app
            lista.buscar(new Faker().regexify("[a-z]{12}"));
            assertThat(lista.estaVazia()).as("Mensagem 'Não há tarefas aqui.'").isTrue();
            lista.fecharBusca();
        });

        etapa("3. Ordenar por título: ordem alfabética", () -> {
            lista.abrirOrdenacao().ordenarPor(PainelOrdenacao.ORDEM_POR_TITULO);
            // containsExactly confere a ordem exata; isSortedAccordingTo confere que ela é
            // alfabética pelas regras do português (acentos e maiúsculas tratados corretamente)
            assertThat(tarefasDoTesteNaOrdemExibida())
                    .containsExactly(APLICAR_PATCH, REVISAR_DOC, REVISAR_PR)
                    .isSortedAccordingTo(Collator.getInstance(Locale.of("pt", "BR")));
        });

        etapa("4. Ordenar por prioridade: prioridade alta no topo", () -> {
            lista.abrirOrdenacao().ordenarPor(PainelOrdenacao.ORDEM_POR_PRIORIDADE);
            assertThat(tarefasDoTesteNaOrdemExibida()).containsExactly(APLICAR_PATCH, REVISAR_DOC, REVISAR_PR);
        });

        etapa("5. Cadastrar tarefa com vencimento ontem: agrupada como \"Atrasado\"", () -> {
            // Vencimento calculado a partir da data do dia: o teste funciona em qualquer data
            lista.tocarEmNovaTarefa()
                    .informarTitulo(CERTIFICADO)
                    .definirVencimento(LocalDate.now().minusDays(1))
                    .salvar();
            // obterGrupoDaTarefa devolve o cabeçalho sob o qual a tarefa aparece na lista
            assertThat(lista.obterGrupoDaTarefa(CERTIFICADO)).hasValue("Atrasado");
        });

        // Limpeza: remove o que o teste criou, para não interferir nos próximos testes.
        etapa("6. Excluir as tarefas criadas (limpeza da massa)", () -> {
            for (String tarefa : List.of(REVISAR_PR, APLICAR_PATCH, REVISAR_DOC, CERTIFICADO)) {
                lista = lista.abrirTarefa(tarefa).excluir();
            }
            assertThat(lista.obterTitulosDasTarefas()).doesNotContainAnyElementsOf(TAREFAS_DO_TESTE);
        });
    }

    /** Considera somente as tarefas deste teste, preservando a ordem exibida na tela. */
    private List<String> tarefasDoTesteNaOrdemExibida() {
        return lista.obterTitulosDasTarefas().stream().filter(TAREFAS_DO_TESTE::contains).toList();
    }
}

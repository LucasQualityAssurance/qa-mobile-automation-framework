package base;

import driver.GerenciadorDriver;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.NavegacaoApp;
import pages.TelaListaTarefas;

/**
 * Base de todos os testes. O aplicativo permanece aberto durante toda a suíte:
 * antes de cada teste ele apenas é levado de volta à lista "Minhas tarefas".
 * <p>
 * Ao estender esta classe, o teste recebe:
 * <ul>
 *   <li>a sessão Appium já aberta (pela {@link ExtensaoAppium});</li>
 *   <li>a variável {@link #lista}, já posicionada na tela "Minhas tarefas";</li>
 *   <li>o método {@link #etapa(String, Runnable)}, para registrar cada passo do fluxo;</li>
 *   <li>screenshot ao final do teste e, se ele falhar, screenshot e XML da tela no relatório;</li>
 *   <li>logs da execução no terminal, no arquivo {@code target/logs/execucao_<data-hora>.log} e
 *       no Allure ("Log da etapa" em cada etapa e "Log completo do teste" no teste).</li>
 * </ul>
 * Exemplo:
 * <pre>{@code
 * etapa("1. Criar a tarefa", () -> {
 *     lista.criarTarefa("Atualizar dependências");
 *     assertThat(lista.exibeTarefa("Atualizar dependências")).isTrue();
 * });
 * }</pre>
 */
@Epic("Tasks.org - Android")
@ExtendWith(ExtensaoAppium.class)
public abstract class TesteBase {

    /** Logger com o nome "ETAPA": é o que aparece como [ETAPA] nas linhas do terminal. */
    private static final Logger LOG = LoggerFactory.getLogger("ETAPA");

    /**
     * Tela principal, ponto de partida de todo teste. Reatribua quando um método devolver uma nova
     * instância (ex.: {@code lista = edicao.salvar();}).
     */
    protected TelaListaTarefas lista;

    /**
     * Roda antes de cada teste: traz o app para frente, se outro app estiver por cima, e volta
     * para "Minhas tarefas" a partir de qualquer tela em que o teste anterior tenha parado.
     */
    @BeforeEach
    void prepararTelaInicial() {
        GerenciadorDriver.garantirAplicativoEmPrimeiroPlano();
        lista = new NavegacaoApp().irParaMinhasTarefas();
    }

    /**
     * Executa uma etapa do fluxo e a registra em três lugares:
     * <ul>
     *   <li><b>terminal</b>: a descrição como {@code [ETAPA]} e, em caso de falha, o erro;</li>
     *   <li><b>relatório Allure</b>: um passo com a descrição, contendo o screenshot da tela ao
     *       final da etapa e o "Log da etapa" (todas as ações e esperas feitas dentro dela);</li>
     *   <li><b>arquivo de log</b> da execução, em {@code target/logs}.</li>
     * </ul>
     * Se algo dentro da etapa falhar, o log dela é anexado mesmo assim e o erro segue adiante,
     * encerrando o teste: as etapas seguintes não são executadas.
     *
     * @param descricao texto que aparece no terminal e no relatório. Comece pelo número da etapa
     *                  ("1. ...", "2. ...") para facilitar a leitura.
     * @param acao      o que a etapa faz: ações nas telas seguidas das validações ({@code assertThat}).
     */
    protected void etapa(String descricao, Runnable acao) {
        // Zera o log da etapa antes da primeira linha, para que ele comece pela descrição.
        CapturaLog.iniciarEtapa();
        LOG.info(descricao);
        long inicio = System.nanoTime();
        Allure.step(descricao, () -> {
            try {
                acao.run();
                Evidencias.anexarScreenshot(descricao);
                LOG.debug("Etapa concluída em {} ms", (System.nanoTime() - inicio) / 1_000_000);
            } catch (RuntimeException | AssertionError erro) {
                LOG.error("Etapa FALHOU após {} ms: {}", (System.nanoTime() - inicio) / 1_000_000, erro.getMessage());
                throw erro;
            } finally {
                // Anexado dentro do passo do Allure, tanto quando a etapa passa quanto quando falha.
                Evidencias.anexarLog("Log da etapa", CapturaLog.coletarEtapa());
            }
        });
    }
}

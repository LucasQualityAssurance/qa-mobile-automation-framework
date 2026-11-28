package base;

import config.Configuracao;
import driver.GerenciadorDriver;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Extensão JUnit que cuida de tudo o que acontece "em volta" de cada teste, para que as classes
 * de teste fiquem só com o fluxo. Ela:
 * <ul>
 *   <li>inicia uma única sessão Appium para toda a suíte e a encerra ao final;</li>
 *   <li>registra o ambiente da execução na visão geral do relatório Allure;</li>
 *   <li>registra no log o início e o resultado de cada teste, com a duração;</li>
 *   <li>anexa ao relatório Allure o "Log completo do teste" e as evidências (screenshot e,
 *       em caso de falha, a hierarquia da tela).</li>
 * </ul>
 * Não é preciso usá-la diretamente: o {@link TesteBase} já a ativa com {@code @ExtendWith}.
 * <p>
 * Exemplo do que aparece no terminal:
 * <pre>
 * INFO  [TESTE] ==================================================================
 * INFO  [TESTE] INÍCIO: Cadastro de tarefa &gt; Cadastrar tarefa completa com ...
 * INFO  [ETAPA] 1. Validar a tela inicial "Minhas tarefas"
 * INFO  [TelaListaTarefas] Tocar: ...
 * INFO  [TESTE] RESULTADO: PASSOU em 111,4 s
 * </pre>
 */
public class ExtensaoAppium implements BeforeAllCallback, BeforeEachCallback, AfterTestExecutionCallback,
        LifecycleMethodExecutionExceptionHandler {

    /** Logger com o nome "TESTE": é o que aparece como [TESTE] nas linhas do terminal. */
    private static final Logger LOG = LoggerFactory.getLogger("TESTE");
    private static final String SEPARADOR = "=".repeat(70);

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ExtensaoAppium.class);
    /** Chave do instante de início do teste, guardado para calcular a duração ao final. */
    private static final String INICIO_TESTE = "inicio-teste";

    @Override
    public void beforeAll(ExtensionContext contexto) {
        // O recurso fica no contexto raiz: é fechado automaticamente ao fim de toda a execução.
        contexto.getRoot().getStore(NAMESPACE)
                .computeIfAbsent("sessao-appium", chave -> new SessaoAppium(), SessaoAppium.class);
    }

    /**
     * Roda antes do {@code @BeforeEach} do teste: zera o log do teste anterior e registra o
     * início. Assim o "Log completo do teste" inclui também a preparação da tela inicial.
     */
    @Override
    public void beforeEach(ExtensionContext contexto) {
        CapturaLog.iniciarTeste();
        contexto.getStore(NAMESPACE).put(INICIO_TESTE, System.nanoTime());
        LOG.info(SEPARADOR);
        LOG.info("INÍCIO: {}", nomeDoTeste(contexto));
        contexto.getTestMethod().ifPresent(metodo ->
                LOG.debug("Método: {}.{}", metodo.getDeclaringClass().getSimpleName(), metodo.getName()));
    }

    /** Roda logo após o método {@code @Test}, tenha ele passado ou falhado. */
    @Override
    public void afterTestExecution(ExtensionContext contexto) {
        boolean falhou = contexto.getExecutionException().isPresent();
        if (falhou) {
            LOG.error("RESULTADO: FALHOU em {}: {}", duracao(contexto),
                    contexto.getExecutionException().get().getMessage());
        } else {
            LOG.info("RESULTADO: PASSOU em {}", duracao(contexto));
        }

        if (GerenciadorDriver.sessaoAtiva()) {
            if (falhou) {
                anexarEvidenciasDaFalha();
            } else if (Configuracao.obterBooleano("evidencia.sempre")) {
                Evidencias.anexarScreenshot("Tela ao final do teste");
            }
        }
        // Por último, para incluir também as linhas acima (resultado e captura das evidências).
        Evidencias.anexarLog("Log completo do teste", CapturaLog.coletarTeste());
    }

    /** Falhas na preparação (@BeforeEach) não passam pelo afterTestExecution: anexa as evidências aqui. */
    @Override
    public void handleBeforeEachMethodExecutionException(ExtensionContext contexto, Throwable erro) throws Throwable {
        LOG.error("RESULTADO: FALHOU na preparação da tela inicial, em {}: {}", duracao(contexto), erro.getMessage());
        if (GerenciadorDriver.sessaoAtiva()) {
            anexarEvidenciasDaFalha();
        }
        Evidencias.anexarLog("Log completo do teste", CapturaLog.coletarTeste());
        throw erro;
    }

    @Override
    public void handleAfterEachMethodExecutionException(ExtensionContext contexto, Throwable erro) throws Throwable {
        LOG.error("Falha após o teste (@AfterEach): {}", erro.getMessage());
        if (GerenciadorDriver.sessaoAtiva()) {
            anexarEvidenciasDaFalha();
        }
        throw erro;
    }

    private static void anexarEvidenciasDaFalha() {
        Evidencias.anexarScreenshot("Tela no momento da falha");
        Evidencias.anexarPageSource("Hierarquia da tela no momento da falha");
    }

    /** "Nome da classe &gt; nome do teste", como aparece no relatório (usa o {@code @DisplayName}). */
    private static String nomeDoTeste(ExtensionContext contexto) {
        return contexto.getParent()
                .map(classe -> classe.getDisplayName() + " > " + contexto.getDisplayName())
                .orElse(contexto.getDisplayName());
    }

    /** Tempo desde o início do teste, em segundos (ou milissegundos, se for menos de 1 s). */
    private static String duracao(ExtensionContext contexto) {
        Long inicio = contexto.getStore(NAMESPACE).get(INICIO_TESTE, Long.class);
        if (inicio == null) {
            return "tempo desconhecido";
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        return ms < 1000 ? ms + " ms" : String.format("%.1f s", ms / 1000.0);
    }

    /** Recurso que mantém a sessão viva durante a suíte. */
    private static final class SessaoAppium implements AutoCloseable {

        private SessaoAppium() {
            GerenciadorDriver.iniciarSessao();
            AllureAmbiente.registrar(GerenciadorDriver.obterDriver());
        }

        @Override
        public void close() {
            GerenciadorDriver.encerrarSessao();
        }
    }
}

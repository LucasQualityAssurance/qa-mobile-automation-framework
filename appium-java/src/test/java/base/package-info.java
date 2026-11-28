/**
 * Infraestrutura comum a todos os testes.
 * <ul>
 *   <li>{@link base.TesteBase}: classe que todo teste estende. Leva o app à lista
 *       "Minhas tarefas" antes de cada teste e oferece o método {@code etapa(...)}.</li>
 *   <li>{@link base.ExtensaoAppium}: extensão do JUnit que abre a sessão Appium uma única vez,
 *       registra o início e o resultado de cada teste e anexa log e evidências ao relatório.</li>
 *   <li>{@link base.Evidencias}: anexa ao Allure o screenshot, a hierarquia da tela (XML) e os logs.</li>
 *   <li>{@link base.CapturaLog}: guarda em memória as linhas de log de cada etapa e de cada teste,
 *       para que sejam anexadas ao Allure.</li>
 *   <li>{@code AllureAmbiente}: grava aparelho, versão do Android e afins na visão geral do relatório.</li>
 * </ul>
 * Ordem do que acontece numa execução:
 * <pre>
 *  1. ExtensaoAppium.beforeAll      → abre a sessão Appium (só no primeiro teste)
 *                                     e limpa os dados do app, se configurado
 *  2. ExtensaoAppium.beforeEach     → zera o log e registra "INÍCIO: nome do teste"
 *  3. TesteBase.prepararTelaInicial → leva o app até "Minhas tarefas"
 *  4. método @Test                  → executa as etapas do fluxo; cada etapa recebe
 *                                     screenshot e "Log da etapa" no Allure
 *  5. ExtensaoAppium                → registra "RESULTADO: PASSOU/FALHOU em X s" e anexa
 *                                     screenshot (e XML, em caso de falha) e o
 *                                     "Log completo do teste"
 *  6. repete 2 a 5 para os demais testes
 *  7. fim da execução               → fecha a sessão Appium
 * </pre>
 *
 * <h2>Onde ficam os logs</h2>
 * <ul>
 *   <li><b>Terminal:</b> nível INFO. Início e resultado dos testes, etapas e ações nas telas.</li>
 *   <li><b>Allure:</b> nível DEBUG, que inclui as esperas e os localizadores. Abra a etapa e
 *       clique em "Log da etapa", ou role até o fim do teste para ver o "Log completo do teste".</li>
 *   <li><b>Arquivo:</b> nível DEBUG, um por execução, em {@code target/logs}.</li>
 * </ul>
 * Os níveis e os destinos são configurados no {@code src/test/resources/logback-test.xml}.
 */
package base;

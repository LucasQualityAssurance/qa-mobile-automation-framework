package base;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;

import java.nio.charset.StandardCharsets;

/**
 * Appender do Logback que guarda em memória as linhas de log da execução, para que sejam
 * anexadas ao relatório Allure.
 * <p>
 * <b>Por que existe:</b> o terminal mostra só o essencial (nível INFO). Quando um teste falha,
 * quem investiga precisa também do DEBUG: quais esperas foram feitas, com qual localizador e
 * quanto tempo levaram. Este appender recebe tudo (inclusive DEBUG) e entrega ao relatório.
 * <p>
 * Mantém dois registros, ambos por thread:
 * <ul>
 *   <li><b>etapa</b>: só o que foi registrado durante a {@code etapa(...)} em andamento. É anexado
 *       à própria etapa no Allure como "Log da etapa" ({@link TesteBase#etapa});</li>
 *   <li><b>teste</b>: tudo o que foi registrado do início ao fim do teste, inclusive a preparação
 *       da tela inicial. É anexado ao teste como "Log completo do teste" ({@link ExtensaoAppium}).</li>
 * </ul>
 * <b>Onde é ligado:</b> no {@code logback-test.xml}, no appender chamado {@code ALLURE}.
 * Não é preciso chamar esta classe nos testes: a {@link ExtensaoAppium} e o {@link TesteBase}
 * já cuidam de iniciar e coletar os registros.
 */
public class CapturaLog extends AppenderBase<ILoggingEvent> {

    private static final ThreadLocal<StringBuilder> LOG_ETAPA = ThreadLocal.withInitial(StringBuilder::new);
    private static final ThreadLocal<StringBuilder> LOG_TESTE = ThreadLocal.withInitial(StringBuilder::new);

    /** Formata cada linha (data, nível, origem e mensagem); definido no {@code logback-test.xml}. */
    private Encoder<ILoggingEvent> encoder;

    /** Chamado pelo Logback ao ler o {@code <encoder>} do {@code logback-test.xml}. */
    public void setEncoder(Encoder<ILoggingEvent> encoder) {
        this.encoder = encoder;
    }

    @Override
    public void start() {
        if (encoder == null) {
            addError("Nenhum encoder configurado para o appender " + name);
            return;
        }
        encoder.start();
        super.start();
    }

    /** Recebe cada linha de log da execução e a guarda nos dois registros. */
    @Override
    protected void append(ILoggingEvent evento) {
        String linha = new String(encoder.encode(evento), StandardCharsets.UTF_8);
        LOG_ETAPA.get().append(linha);
        LOG_TESTE.get().append(linha);
    }

    /** Começa um novo teste: descarta o que sobrou do anterior. */
    public static void iniciarTeste() {
        LOG_TESTE.get().setLength(0);
        LOG_ETAPA.get().setLength(0);
    }

    /** Começa uma nova etapa: o log da etapa passa a conter só o que vier a partir daqui. */
    public static void iniciarEtapa() {
        LOG_ETAPA.get().setLength(0);
    }

    /** Devolve o log da etapa em andamento e o esvazia. */
    public static String coletarEtapa() {
        return coletar(LOG_ETAPA.get());
    }

    /** Devolve o log completo do teste e o esvazia. */
    public static String coletarTeste() {
        return coletar(LOG_TESTE.get());
    }

    private static String coletar(StringBuilder registro) {
        String texto = registro.toString();
        registro.setLength(0);
        return texto;
    }
}

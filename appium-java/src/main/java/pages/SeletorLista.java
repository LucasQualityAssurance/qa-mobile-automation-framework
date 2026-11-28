package pages;

import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Diálogo de escolha da lista à qual a tarefa pertence.
 * <p>
 * <b>Quando aparece:</b> ao tocar na linha da lista na {@link TelaEdicaoTarefa}.
 * <p>
 * <b>O que tem na tela:</b> as listas disponíveis ("Lista padrão" e as criadas pelo usuário).
 * Tocar em uma delas já confirma a escolha; não há botão "OK".
 * <p>
 * <b>Para onde vai:</b> o diálogo fecha e a tela de edição continua aberta.
 * <p>
 * <b>Como usar nos testes:</b> normalmente não é usada direto. A {@link TelaEdicaoTarefa} abre este
 * diálogo em {@code edicao.selecionarLista("Projetos de TI")}. A lista precisa existir antes
 * (ver {@code MenuLateral.criarLista}).
 */
public class SeletorLista extends BasePage {

    /** O diálogo inteiro (testTag do Compose). Some da tela quando uma lista é escolhida. */
    private static final By DIALOGO = AppiumBy.id("list_picker");

    /** Espera o diálogo aparecer. */
    public SeletorLista aguardarAbertura() {
        esperarVisivel(DIALOGO);
        return this;
    }

    /** Toca na lista pelo nome e espera o diálogo fechar. */
    @Step("Escolher a lista \"{nomeLista}\"")
    public void selecionar(String nomeLista) {
        clicar(porTexto(nomeLista));
        esperarDesaparecer(DIALOGO);
    }
}

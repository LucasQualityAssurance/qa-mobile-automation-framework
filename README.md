# qa-mobile-automation-framework

[![CI](https://github.com/LucasQualityAssurance/qa-mobile-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/LucasQualityAssurance/qa-mobile-automation-framework/actions/workflows/ci.yml)
[![Relatório Allure](https://img.shields.io/badge/relatório-online-2f6fde)](https://lucasqualityassurance.github.io/qa-mobile-automation-framework/)
![Java](https://img.shields.io/badge/Java-21-orange)
![Appium](https://img.shields.io/badge/Appium-UiAutomator2-662d91)
![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-BDD-23d96c?logo=cucumber&logoColor=white)
![Allure](https://img.shields.io/badge/Allure-Report-yellow)
![License](https://img.shields.io/badge/license-MIT-blue)

Portfólio de automação de testes **Mobile** em **Java + Appium**, com duas abordagens para o mesmo
aplicativo Android: testes escritos **100% em Java** com JUnit e testes **BDD com Cucumber**. Os
dois projetos cobrem os mesmos fluxos do app, geram relatório no **Allure**, com screenshot e log
de cada etapa, e rodam automaticamente no **GitHub Actions**, em um emulador Android.

📊 **[Ver os relatórios da última execução](https://lucasqualityassurance.github.io/qa-mobile-automation-framework/)** (Allure e Cucumber, publicados no GitHub Pages).

## Aplicativo testado

Os testes automatizam o [**Tasks.org**](https://github.com/tasks/tasks), um gerenciador de tarefas
Android **open source**. Ele reúne situações comuns do dia a dia de QA mobile: formulários,
seletores de data, diálogos de confirmação, menu lateral, busca, ordenação, listas agrupadas e
telas construídas com Jetpack Compose e com Views tradicionais.

## Projetos

| Pasta | Abordagem | Status |
|---|---|---|
| [`appium-java/`](appium-java) | Java puro: JUnit + Page Object Model | ✅ Pronto |
| [`appium-java-cucumber/`](appium-java-cucumber) | BDD: Cucumber + Gherkin em português + Page Object Model | ✅ Pronto |

Cada pasta é um projeto Maven independente, com o próprio `pom.xml` e o próprio README explicando
como rodar.

### appium-java: Java 100%

Testes escritos em Java com **JUnit**, seguindo o padrão **Page Object Model**: cada tela do app
tem uma classe com seus localizadores e ações, e os testes só conversam com essas classes.

- 3 fluxos ponta a ponta e detalhados: cadastro completo de tarefa, ciclo de vida da tarefa
  (editar, concluir, reabrir e excluir) e organização da lista (busca, ordenação e atrasadas).
- Cada etapa do fluxo vira um passo no relatório Allure, com screenshot e "Log da etapa"; cada
  teste traz também o "Log completo do teste".
- Log de cada execução no terminal e em arquivo (`target/logs`), com início, resultado e duração
  de cada teste.
- Código comentado para quem chega ao projeto: cada teste tem um guia "Como ler este teste" e cada
  tela traz um exemplo de uso.

👉 Detalhes, fluxos e passo a passo em [`appium-java/README.md`](appium-java/README.md).

### appium-java-cucumber: BDD

Os mesmos fluxos escritos como cenários em **Gherkin** (`Dado / Quando / Então`), em português,
ligados a step definitions em Java e executados pelo **Cucumber** sobre a JUnit Platform.

- 5 cenários em 3 funcionalidades, cada um percorrendo uma jornada de negócio (`Regra`) sobre a
  mesma massa de dados.
- Cenários independentes: cada um prepara e limpa a própria massa, mesmo quando falha.
- Execução por tags (`@smoke`, `@cadastro`, `@ciclo-vida`, `@organizacao`) e dry-run para conferir
  os passos sem aparelho.
- Cada passo no Allure com screenshot e "Log da etapa"; o cenário traz o "Log completo do cenário".

👉 Detalhes, cenários e passo a passo em [`appium-java-cucumber/README.md`](appium-java-cucumber/README.md).

### Qual escolher?

| | `appium-java` | `appium-java-cucumber` |
|---|---|---|
| Quem lê os testes | Pessoas desenvolvedoras e QA | Também negócio e produto (Gherkin em português) |
| Onde fica o fluxo | Na classe de teste, em `etapa(...)` | No arquivo `.feature`; o código fica nos passos |
| Organização | 1 teste longo por fluxo | 1 cenário por jornada, agrupado por `Regra` |
| Seleção do que rodar | `-Psmoke` ou `-Dtest=Classe` | `-Psmoke` ou `-Dcucumber.filter.tags=...` |
| Page Objects | Mesmo padrão nos dois projetos | Mesmo padrão nos dois projetos |

## Estrutura do repositório

```
qa-mobile-automation-framework/
├── .github/
│   ├── workflows/ci.yml     # CI: roda os dois projetos no emulador e publica os relatórios no GitHub Pages
│   ├── scripts/rodar-testes.sh  # Instala o app, sobe o Appium e roda os testes dentro do emulador
│   └── pages/index.html     # Página inicial dos relatórios publicados
├── appium-java/             # Projeto JUnit + Page Object Model
├── appium-java-cucumber/    # Projeto BDD com Cucumber + Page Object Model
├── LICENSE
└── README.md
```

## Tecnologias

| Ferramenta | Uso |
|---|---|
| Java 21 | Linguagem dos testes |
| Appium + UiAutomator2 | Controle do aplicativo Android |
| Appium Java Client / Selenium 4 | API de automação usada pelo código |
| JUnit | Execução dos testes do `appium-java` e motor do Cucumber |
| Cucumber | Cenários BDD do `appium-java-cucumber` |
| AssertJ | Validações legíveis e com mensagens claras |
| Logback | Logs da execução no terminal e nos anexos do Allure |
| Maven | Build, dependências e execução pela linha de comando |
| Allure Report | Relatório com os passos, screenshots e logs de cada teste |
| GitHub Actions | Integração contínua, com emulador Android |

## Relatórios

Os relatórios da última execução na `main` ficam publicados no **GitHub Pages**:
**https://lucasqualityassurance.github.io/qa-mobile-automation-framework/**

| Relatório | Conteúdo |
|---|---|
| Allure: `appium-java` | Cada teste com suas etapas, screenshots, logs e o ambiente da execução |
| Allure: `appium-java-cucumber` | Passos do Gherkin, cenários agrupados por funcionalidade, screenshots e logs |
| HTML do Cucumber | Relatório nativo do Cucumber, em um único arquivo |

## Integração contínua (GitHub Actions)

O workflow [`ci.yml`](.github/workflows/ci.yml) roda a cada push ou pull request na `main` e
também pode ser disparado manualmente na aba **Actions**. Ele:

1. roda os dois projetos **em paralelo** (um job para cada), cada um com o próprio **emulador
   Android 14** (Pixel 6) criado na máquina do GitHub, com JDK 21 e cache do Maven e do emulador;
2. instala o **Tasks.org 15.14.1** (APK oficial do F-Droid publicado no
   [GitHub do app](https://github.com/tasks/tasks/releases)), sobe o **Appium** com o driver
   UiAutomator2 e deixa o emulador em **português (Brasil)**;
3. gera os relatórios Allure, mesmo quando algum teste falha;
4. publica os relatórios e os logs (Appium e testes) como artefatos da execução, por 14 dias;
5. na `main`, publica os relatórios no **GitHub Pages**.

No disparo manual dá para informar uma expressão de tags do Cucumber (ex.: `@smoke or @ciclo-vida`)
para rodar só parte dos cenários do `appium-java-cucumber`.

O CI não usa nenhum dado de aparelho físico: o `config.local.properties` é ignorado pelo Git, e o
ambiente mostrado no relatório é sempre o do emulador.

## Como rodar localmente

Pré-requisitos: **JDK 21**, **Maven 3.9+**, **Node.js**, **Appium** com o driver
**UiAutomator2**, **Android Platform-Tools** e um aparelho Android (físico ou emulador) com o
Tasks.org instalado e em **português (Brasil)**.

```bash
git clone https://github.com/LucasQualityAssurance/qa-mobile-automation-framework.git

# Em outro terminal, deixe o servidor Appium rodando:
appium --address 127.0.0.1 --port 4723

# Projeto JUnit
cd qa-mobile-automation-framework/appium-java
mvn clean test
mvn allure:serve

# Projeto BDD
cd ../appium-java-cucumber
mvn clean test
mvn allure:serve
```

O passo a passo completo (instalação, configuração do aparelho, IntelliJ, relatório e solução de
problemas) está no README de cada projeto.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).

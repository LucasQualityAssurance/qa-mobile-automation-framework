#!/usr/bin/env bash
# Executado pelo CI depois que o emulador termina de inicializar.
# Instala o Tasks.org, sobe o servidor Appium e roda os testes do módulo informado em $MODULO.
#
# Variáveis de ambiente:
#   MODULO  appium-java ou appium-java-cucumber (obrigatória)
#   TAGS    filtro de tags do Cucumber (opcional, só no appium-java-cucumber)
set -euo pipefail

: "${MODULO:?Informe o módulo na variável MODULO}"
RAIZ="$(pwd)"
URL_APPIUM="http://127.0.0.1:4723"

echo "Emulador conectado:"
adb devices

echo "Instalando o Tasks.org no emulador"
adb install -r -g tasks.apk

echo "Iniciando o servidor Appium em $URL_APPIUM"
appium --address 127.0.0.1 --port 4723 --log-no-colors > "$RAIZ/appium-$MODULO.log" 2>&1 &

for _ in $(seq 1 30); do
  if curl -sf "$URL_APPIUM/status" > /dev/null; then
    echo "Servidor Appium disponível"
    break
  fi
  sleep 2
done
curl -sf "$URL_APPIUM/status" > /dev/null || {
  echo "::error title=Appium indisponível::O servidor Appium não respondeu em $URL_APPIUM/status"
  cat "$RAIZ/appium-$MODULO.log"
  exit 1
}

# O emulador vem em inglês: o Appium muda o idioma para português (Brasil), o mesmo que os testes esperam.
OPCOES=(-B clean test -Ddispositivo.idioma=pt -Ddispositivo.pais=BR)

cd "$RAIZ/$MODULO"
if [ "$MODULO" = "appium-java-cucumber" ] && [ -n "${TAGS:-}" ]; then
  echo "Rodando só os cenários com as tags: $TAGS"
  mvn "${OPCOES[@]}" "-Dcucumber.filter.tags=$TAGS"
else
  mvn "${OPCOES[@]}"
fi

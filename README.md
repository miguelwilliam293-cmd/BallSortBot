# Ball Sort Bot Android V1

Protótipo Android 11+ para um tabuleiro de 8 tubos, 6 cores, 4 bolas por cor. Funciona localmente, sem rede. O serviço de acessibilidade captura a tela e toca somente durante uma sessão iniciada manualmente; interrompe se o aplicativo ou o tabuleiro mudar de forma inesperada. Não coleta nem envia imagens. Use apenas se o jogo permitir automação, sem anúncios ou recompensas.

## Compilação
Abra Actions, selecione Compilar APK Android e execute Run workflow. Após sucesso, baixe o artefato BallSortBot-APK e extraia app-debug.apk.

## Uso
Ative o serviço de acessibilidade, inicie uma sessão e volte ao jogo em 10 segundos. O botão PARAR interrompe a sessão. Abra a próxima fase manualmente. O reconhecimento usa posições e cores fixas do layout de referência. Ainda não testado no dispositivo real.

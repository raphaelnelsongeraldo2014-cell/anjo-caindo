# Anjo Caido Mobile

Aplicativo Android nativo para as ferramentas seguras do painel Anjo Caido.

## Abrir e executar no Android Studio

1. Instale o Android Studio em `https://developer.android.com/studio`.
2. Baixe e extraia `AnjoCaidoMobile.zip`.
3. No Android Studio, escolha **Open** e selecione a pasta extraida `AnjoCaidoMobile`.
4. Aguarde o Gradle Sync terminar. Se solicitado, instale Android SDK Platform 35 pelo SDK Manager.
5. Para usar um celular: ative **Opcoes do desenvolvedor** e **Depuracao USB** no Android, conecte-o por USB e aceite a autorizacao na tela do celular.
6. No Android Studio, selecione o dispositivo na barra superior e pressione **Run** (triangulo verde).

O app tem consultas publicas de IP e clima, rede local, conectividade, DNS, informacoes do dispositivo e validacao local de digitos do CPF. O CPF nao e enviado nem salvo. A consulta de IP envia o endereco solicitado para `ipwho.is`; clima usa Open-Meteo. O app nao pede permissao para acessar contatos, localizacao ou arquivos.

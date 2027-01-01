# Anjo Caido Mobile

Aplicativo Android nativo para as ferramentas seguras do painel Anjo Caido.

## Abrir e executar no Android Studio

1. Instale o Android Studio em `https://developer.android.com/studio`.
2. Baixe e extraia `AnjoCaidoMobile.zip`.
3. No Android Studio, escolha **Open** e selecione a pasta extraida `AnjoCaidoMobile`.
4. Aguarde o Gradle Sync terminar. Se solicitado, instale Android SDK Platform 35 pelo SDK Manager.
5. Para usar um celular: ative **Opcoes do desenvolvedor** e **Depuracao USB** no Android, conecte-o por USB e aceite a autorizacao na tela do celular.
6. No Android Studio, selecione o dispositivo na barra superior e pressione **Run** (triangulo verde).

O menu inclui diagnostico HTTPS passivo, consulta de IP publico, um unico teste TCP restrito as portas 80 e 443, verificacao SSL/TLS, auditoria passiva de cabecalhos HTTP, logs locais exportaveis e informacoes do sistema. Use os diagnosticos web apenas em sites publicos que voce possui ou tem autorizacao para verificar. O CPF nao e consultado no app. A consulta de IP envia o endereco solicitado para `ipwho.is`; os logs guardam apenas data e nome da funcao, sem enderecos informados. O app nao pede permissao para acessar contatos, localizacao ou arquivos.

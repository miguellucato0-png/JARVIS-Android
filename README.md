# JARVIS Android — base inicial

Projeto Android nativo em Java, compilável pelo GitHub Actions. Requer Android Studio/Gradle com Android SDK 35 para compilação local.

## O que esta base já implementa
- Interface escura com tema azul/ciano.
- Reconhecimento de voz por serviço de reconhecimento instalado no Android.
- Resposta falada por Text-to-Speech.
- Abertura de apps pelo nome e lista de apps que oferecem launcher.
- Abertura do discador (o usuário confirma a ligação).
- Atalho para abrir WhatsApp; envio de mensagens ainda precisa de fluxo específico e confirmação.
- Criação de alarmes pelo aplicativo de relógio do Android.
- Consulta de clima abrindo uma busca web (não é previsão integrada dentro do JARVIS).
- Serviço de primeiro plano e esfera flutuante arrastável; tocar na esfera abre o app principal.

## Ainda não implementado
- Integração com IA/API e backend seguro para guardar chaves.
- Conversa de voz diretamente dentro da esfera flutuante.
- Envio automatizado de mensagens, leitura de conversas e controle irrestrito de outros apps.
- Consulta meteorológica integrada com dados estruturados.

## Compilar
O workflow `.github/workflows/compilar.yml` compila `app-debug.apk` quando houver push para `main` ou execução manual em Actions.

## Permissões
Para usar a esfera, abra o app, toque em “Ativar esfera flutuante” e autorize “Exibir sobre outros apps”. O Android pode encerrar serviços em segundo plano conforme bateria e políticas do aparelho.

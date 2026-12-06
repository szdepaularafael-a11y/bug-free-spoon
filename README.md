# NEXUS SUPERPHONE X

Projeto Android nativo inicial para personalização e diagnóstico do smartphone.

## Funcionalidades implementadas
- Dashboard Android com modelo, versão, memória disponível e bateria.
- Detecção de transporte de rede usando APIs oficiais.
- Teste TCP sob demanda para `cloudflare.com:443` (não equivale ao ping de um jogo).
- Ajuste de brilho da janela do próprio aplicativo.
- Painel flutuante opcional com permissão explícita de sobreposição.
- Interface escura neon e navegação inferior.
- Workflow GitHub Actions para compilar APK de depuração.

## Limites honestos
Este projeto não é um hypervisor, não faz root, não desbloqueia bootloader, não modifica kernel, não aumenta RAM física e não altera a GPU. O brilho ajustado afeta a janela do app, não todos os aplicativos. O painel flutuante é um atalho visual.

## Compilar no GitHub
1. Crie um repositório vazio.
2. Extraia o conteúdo deste ZIP e envie os arquivos e pastas para a raiz do repositório. **Não envie apenas o ZIP compactado como um único arquivo.**
3. Abra a aba **Actions** e habilite workflows se o GitHub solicitar.
4. Execute `Android Build` em **Actions → Android Build → Run workflow**, ou faça um push na branch principal.
5. Aguarde o workflow terminar. Baixe o artefato `NEXUS-SUPERPHONE-X-debug-apk` na página da execução.
6. Extraia o artefato e instale `app-debug.apk` no Android, permitindo instalação da fonte usada se necessário.

## Requisitos de build
- JDK 17
- Gradle 8.9
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3
- Kotlin Android plugin 2.0.21

## Segurança
Revise as permissões antes de distribuir. O APK do workflow é uma compilação de depuração, não uma versão assinada para publicação na Play Store.

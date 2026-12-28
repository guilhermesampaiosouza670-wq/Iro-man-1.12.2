# CI do INJOGAVEL REBORN — Forge 1.16.5

## Configuração aplicada
- GitHub Actions disparado em `push` na branch `injogavel-reborn-1.16.5`.
- GitHub Actions disparado em `pull_request` para `main`.
- Temurin JDK 8.
- Gradle 7.3.3.
- Validação do inventário e texturas antes do build.
- Build Forge via `gradle clean build`.
- Upload de `build/libs/*.jar` como artifact por 14 dias, somente após sucesso.
- Upload de diagnósticos mesmo em falha.

## Execuções reais verificadas em 28/12/2026
- Push run: https://github.com/guilhermesampaiosouza670-wq/Iro-man-1.12.2/actions/runs/52195265051 — **failure**.
- Pull request run: https://github.com/guilhermesampaiosouza670-wq/Iro-man-1.12.2/actions/runs/52195276320 — **failure**.

## Causa exata nos logs
As etapas de checkout, configuração do Temurin JDK 8, instalação do Gradle 7.3.3 e setup do Python concluíram com sucesso.
A etapa `Check migration source archive` falhou porque o arquivo `INJOGAVEL_REBORN_FORGE_1.16.5_SOURCE_ATUALIZADO.zip` **não está commitado na raiz desta branch**. Por isso, validação e compilação foram ignoradas; nenhum JAR foi gerado e nenhum artifact de mod foi publicado.

## Ação necessária para destravar
Enviar o arquivo `INJOGAVEL_REBORN_FORGE_1.16.5_SOURCE_ATUALIZADO.zip` (18.3 MB) à raiz da branch `injogavel-reborn-1.16.5` e fazer commit. O workflow já está preparado para extrair a pasta `INJOGAVEL_REBORN_1.16.5_SOURCE`, validar os recursos, compilar e publicar o JAR como artifact.

## Integridade
Nenhuma função foi removida para forçar compilação. Nenhum JAR falso foi criado. O JAR só deve ser anunciado depois de o build completo terminar com sucesso.

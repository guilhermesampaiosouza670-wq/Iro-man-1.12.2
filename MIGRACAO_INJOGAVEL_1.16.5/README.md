# INJOGAVEL REBORN — Migração para Forge 1.16.5

Esta branch foi aberta separadamente de `main` para acompanhar a reconstrução dos mods enviados em `injogavel.zip`.

## Meta
Construir uma base independente para Minecraft Java 1.16.5 / Forge 36.2.42, sem depender do LucraftCore 1.12.2.

## Auditoria dos pacotes enviados
- 422 conjuntos de armaduras catalogados: 137 DFHeroes, 223 Spider-Verse e 62 Matterfall's Ben 10.
- 1.463 peças de armadura registradas na base-fonte local.
- 5.722 recursos/texturas copiados para a base-fonte local.
- 493 receitas de instrução DFHeroes indexadas.
- 15 IDs de poderes passivos mapeados; 42 tipos de habilidade ainda sem implementação.

## Situação real desta branch
Esta branch contém a documentação de acompanhamento da migração. O ZIP completo de 17 MB, os recursos binários e todo o código-fonte gerado ainda não foram sincronizados para o GitHub. A integração disponível permite escrever arquivos de texto e administrar branches, mas não oferece upload binário em lote para o pacote completo.

**Não é um JAR instalável nem um build verificado.** O pacote-fonte local permanece separado até que o conteúdo integral seja importado. Não use os JARs de 1.12.2 no perfil Forge 1.16.5.

## Próximas etapas técnicas
1. Importar o projeto-fonte completo, incluindo os 5.722 recursos.
2. Configurar build ForgeGradle 5.1 com toolchain compatível.
3. Compilar no GitHub Actions.
4. Corrigir erros de compilação e recursos.
5. Implementar poderes ativos, Omnitrix, magia, velocidade, genética e estação Tier I–V.
6. Testar cliente e servidor antes de publicar qualquer JAR.

## Licenças
Texturas, modelos e recursos mantêm os direitos e licenças dos projetos de origem. A extração local não autoriza redistribuição pública. Consulte as licenças originais antes de publicar os recursos.

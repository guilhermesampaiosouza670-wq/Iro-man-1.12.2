# INJOGAVEL REBORN — Forge 1.16.5 (Alpha)

## Conteúdo incluído
- 422 conjuntos de armadura catalogados (DFHeroes, Spider-Verse e Matterfalls).
- 1.463 peças de armadura registradas.
- 5.722 recursos/texturas copiados do pacote-fonte; as 1.463 texturas referenciadas nas armaduras passaram pela validação.
- 493 receitas de armaduras convertidas para o catálogo Fabricator, com mapeamento por conjunto e peça.
- 5 bancadas Fabricator com progressão Tier I–V.
- 14 espaços de ingredientes e consumo pelas quantidades declaradas em cada receita.
- 18 materiais próprios que substituem os itens antigos do LucraftCore/Infinity que não existem no Forge 1.16.5 independente.
- Omnitrix Protótipo, Omnitrix Recalibrado e Ultimatrix, com 10, 20 e 30 perfis de DNA.

## Como usar o Fabricator
1. Crie o Fabricator Tier I com a receita vanilla disponibilizada no livro de receitas.
2. Interaja com a bancada para abrir a interface de 14 entradas.
3. Coloque as quantidades exatas dos ingredientes requeridos e retire o resultado.
4. Crie núcleos de fabricação para avançar; cada núcleo e bancada superior exige recursos do estágio anterior.
5. As receitas das armaduras exigem o núcleo do tier indicado, inclusive as receitas mais raras.

Os materiais antigos que dependiam de LucraftCore foram substituídos por itens próprios e receitas novas com recursos vanilla. Esta é uma progressão independente e jogável, não uma reprodução 1:1 dos balanceamentos e itens externos originais.

## Catálogo completo de DNA
- O seletor do Ultimatrix exibe os 66 retratos originais encontrados no Completed Omnitrix.
- As 30 entradas já implementadas continuam selecionáveis.
- As outras 46 aparecem marcadas como **EM PORTE** e não podem ser ativadas até receberem perfil próprio de forma, poderes e animações. Elas não recebem poderes genéricos.

## Omnitrix
- O Omnitrix Protótipo, o Recalibrado e o Ultimatrix são itens independentes, com 10, 20 e 30 perfis de DNA.
- Os três controladores possuem receitas próprias em uma mesa de trabalho; as gerações superiores exigem o controlador anterior e componentes de tiers mais altos.
- Segure o controlador e pressione R para percorrer o DNA disponível.
- Pressione G para transformar; pressione G novamente para reverter.
- Pressione V para ativar o movimento especial da forma alienígena selecionada; cada família de DNA possui um efeito próprio, com recarga.
- Pressione O para abrir a seleção visual de DNA; clique em um retrato para escolher a forma ou use R para percorrer a lista.
- O HUD mostra retrato, geração do controlador, DNA ativo, tempo restante e recarga do poder especial.
- Partículas e efeitos de som acompanham a transformação e a reversão.
- A duração aumenta por geração e o retorno também ocorre automaticamente ao acabar o tempo.
- Os perfis aplicam conjuntos de efeitos e atributos de jogo de acordo com a espécie selecionada.
- A transformação agora usa uma camada de renderização 3D modular no cliente, que oculta o modelo humano padrão enquanto a forma está ativa e desenha um modelo com proporções e peças tridimensionais próprias por família de DNA (braços extras, cristas, placas cristalinas, capuzes, asas, nadadeiras, cauda, antenas e placas Supremas).
- As 30 formas possuem atlas de textura 64×64 gerados pelo projeto; a geometria é modular em cuboides e ainda não equivale a 30 rigs orgânicos esculpidos com animações próprias. A renderização visual precisa de teste manual em cliente Minecraft; o CI verifica compilação e inicialização do servidor, não a aparência em jogo.

## Controles de armadura
- R seleciona a habilidade compatível seguinte.
- G ativa a habilidade selecionada.
- 30 IDs ativos de armadura foram portados para efeitos de suporte, defesa, visão, mobilidade, proteção térmica, estabilidade gravitacional e crescimento vegetal.
- As habilidades especiais aplicam efeitos ao próprio jogador; não executam ataques contra criaturas.
- Habilidades passivas, mobilidade, visão, proteção e utilidades são aplicadas no servidor e usam cooldown quando necessário.
- Comandos genéricos, loops arbitrários, trocas automáticas de itens, IA avançada e projéteis customizados dos mods antigos continuam documentados como pendentes; o mod não executa comandos arbitrários importados.

## Instalação e teste
- Minecraft Java 1.16.5.
- Forge 36.2.42.
- Coloque o JAR em `mods` de uma instância Forge 1.16.5.
- O GitHub Actions compila o mod, valida os recursos e tenta iniciar um servidor dedicado.
- O teste do servidor não substitui testes de cliente, mundo individual e multiplayer em uma instalação real.

## Licenças e créditos
Consulte `CREDITS_AND_LIMITATIONS.md`. A cópia e a migração local não concedem automaticamente permissão para redistribuir modelos e texturas dos pacotes de origem. Confira as licenças originais antes de publicar o mod.

# Estado da build — INJOGAVEL REBORN 1.16.5

## Inventário da migração
- 422 conjuntos de armaduras catalogados.
- 1.463 peças/itens de armadura registrados.
- 5.722 texturas copiadas; as 1.463 referências de textura de armadura foram validadas.
- 493 receitas antigas indexadas e mapeadas para os itens de armadura correspondentes.

## Funcionalidades integradas na migração
- Três controladores Omnitrix (Protótipo, Recalibrado e Ultimatrix) com 10, 20 e 30 perfis de DNA por efeitos e atributos.
- Controles R para seleção, G para ativação/reversão, V para movimento especial e O para abrir a seleção visual de DNA.
- HUD com retrato, forma selecionada, tempo de transformação e recarga.
- Tela com 10, 20 ou 30 retratos selecionáveis, conforme a geração do controlador.
- Partículas e som de ativação/reversão.
- Movimentos especiais do Omnitrix executados no servidor e com recarga.
- Os efeitos que o jogador possuía antes da transformação são salvos e restaurados ao reverter.
- Fabricator Tier I–V com interface de 14 entradas, catálogo de receitas e consumo das quantidades reais de ingredientes.
- Materiais independentes que substituem itens antigos de LucraftCore/Infinity ausentes nesta versão.
- Efeitos passivos de armaduras, mobilidade, visão, proteção e utilidades compatíveis.
- 13 novas habilidades de suporte/defesa implementadas, elevando a 30 os IDs ativos de armadura suportados.
- As habilidades ativas aplicam efeitos ao próprio jogador; não incluem rotinas de ataque a entidades.

## Limitações conhecidas
- Camada de renderização 3D modular integrada no cliente: substitui visualmente o corpo humano durante a transformação e acrescenta peças específicas por família de DNA; 30 atlas de textura são gerados automaticamente.
- Estado de transformação sincronizado do servidor para o jogador e os clientes que acompanham a entidade.
- Ainda não há 30 rigs orgânicos esculpidos nem animações esqueléticas exclusivas; o teste visual em cliente real permanece pendente.
- O seletor do Ultimatrix exibe 66 retratos do Completed Omnitrix: 30 opções jogáveis no estado atual e 46 entradas bloqueadas, visíveis como pendentes de porte.
- Vários poderes legados e comandos arbitrários dependem dos sistemas antigos do LucraftCore e continuam sem porte.
- As receitas usam materiais substitutos independentes; a progressão não é uma reprodução 1:1 dos mods 1.12.2.
- A inicialização do servidor em CI é um smoke test, não substitui testes manuais de cliente, mundo local e multiplayer.
- Confira CREDITS_AND_LIMITATIONS.md antes de redistribuir recursos de terceiros.

## Compilação
O workflow está configurado para Temurin JDK 8, Gradle 7.3.3 e Forge 1.16.5-36.2.42. O status real de cada execução deve ser confirmado na página do GitHub Actions.

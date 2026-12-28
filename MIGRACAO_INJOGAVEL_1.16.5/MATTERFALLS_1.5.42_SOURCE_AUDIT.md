# Auditoria da fonte Matterfalls Ben 10 Addon 1.5.42

> Relatório de leitura do arquivo enviado pelo usuário. Não redistribui os JSONs, texturas, modelos ou comandos originais.

## Identificação
- Arquivo: `Matterfalls_Ben_10_Addon_1.5.42.zip`
- SHA-256: `fec556eca332b51ab54f4bd97b7fcb9462a1c5e8af7eac25496f0df55102e164`
- Entradas no ZIP: **2089** (1998 arquivos)
- Definições em `assets/albedo/superpowers/`: **118 JSONs**
- Habilidades declaradas nessas definições: **1786**
- Efeitos visuais declarados: **295**
- PNGs em `assets/albedo/textures/`: **457**
- Texturas em `textures/models/albedo/`: **90**
- Referências de textura extraídas dos efeitos: **172 únicas; 0 ausentes no ZIP**

## Tipos de habilidade encontrados

| Tipo | Ocorrências |
|---|---:|
| `lucraftcore:command` | 696 |
| `lucraftcore:command_loop` | 359 |
| `the-fifth-world:potion_immunity` | 92 |
| `lucraftcore:fall_resistance` | 69 |
| `lucraftcore:resistance` | 59 |
| `lucraftcore:strength` | 54 |
| `lucraftcore:health` | 48 |
| `lucraftcore:command_held` | 39 |
| `lucraftcore:jump_boost` | 29 |
| `lucraftcore:tough_lungs` | 28 |
| `lucraftcore:command_on_gain` | 26 |
| `lucraftcore:flight` | 24 |
| `lucraftcore:water_breathing` | 19 |
| `lucraftcore:fire_resistance` | 19 |
| `lucraftcore:knockback_resistance` | 18 |
| `lucraftcore:sprint` | 17 |
| `lucraftcore:command_on_lose` | 15 |
| `lucraftcore:command_toggle` | 15 |
| `lucraftcore:energy_blast` | 12 |
| `lucraftcore:set_punch` | 12 |
| `heroesexpansion:photon_blast` | 12 |
| `lucraftcore:step_assist` | 11 |
| `heroesexpansion:wall_crawling` | 11 |
| `lucraftcore:healing` | 7 |
| `lucraftcore:toggle_power` | 7 |
| `heroesexpansion:precision` | 6 |
| `heroesexpansion:grab_entity` | 6 |
| `the-fifth-world:screech` | 6 |
| `heroesexpansion:heat_vision` | 5 |
| `the-fifth-world:deafness` | 4 |
| `lucraftcore:teleport` | 3 |
| `lucraftcore:punch` | 3 |
| `heroesexpansion:portal` | 3 |
| `speedsterheroes:phasing` | 3 |
| `lucraftcore:invisibility` | 3 |
| `heroesexpansion:x_ray` | 3 |
| `the-fifth-world:mountable` | 3 |
| `heroesexpansion:spider_sense` | 3 |
| `heroesexpansion:lightning_strike` | 2 |
| `heroesexpansion:lightning_attack` | 2 |
| `heroesexpansion:black_hole` | 2 |
| `heroesexpansion:force_field` | 2 |
| `speedsterheroes:water_running` | 2 |
| `speedsterheroes:wall_running` | 2 |
| `heroesexpansion:solar_energy` | 2 |
| `heroesexpansion:energy_absorption` | 2 |
| `speedsterheroes:change_speed` | 2 |
| `heroesexpansion:freeze_breath` | 2 |
| `lucraftcore:potion_punch` | 2 |
| `the-fifth-world:bonemeal_area` | 2 |
| `the-fifth-world:eat_block` | 2 |
| `lucraftcore:fire_punch` | 2 |
| `speedsterheroes:time_remnant` | 2 |
| `heroesexpansion:blindness` | 2 |
| `speedsterheroes:blade` | 1 |
| `heroesexpansion:god_mode` | 1 |
| `heroesexpansion:call_weapon` | 1 |
| `speedsterheroes:arm_vortex` | 1 |
| `speedsterheroes:super_speed` | 1 |

## Tipos de efeito visual

| Efeito | Ocorrências |
|---|---:|
| `skin_overlay` | 133 |
| `skin_change` | 122 |
| `trail` | 23 |
| `glowing_hand` | 9 |
| `hud` | 4 |
| `flickering` | 2 |
| `blade` | 1 |
| `glow` | 1 |

## Dependências citadas nos comandos

| Namespace | Referências |
|---|---:|
| `albedo` | 1342 |
| `minecraft` | 1255 |
| `lucraftcore` | 150 |
| `ebwizardry` | 141 |
| `heroesexpansion` | 79 |
| `pymtech` | 42 |
| `ben_ten` | 20 |
| `speedsterheroes` | 20 |

## Limites do arquivo recebido
- Há **26** arquivos JSON de modelo de item em `models/item/`.
- Foram encontrados **0** arquivos de geometria de entidade (`.geo.json`, `.obj`, `.bbmodel`, `.gltf` ou `.glb`).
- Portanto, este ZIP contém muitas texturas de aparência e definições de poderes, mas não contém geometrias 3D dos corpos dos aliens. As texturas de corpo precisam de um renderer/modelo compatível no mod.
- Os arquivos de habilidade incluem comandos e loops do ecossistema 1.12.2 e dependências externas. Não é seguro executar esses comandos diretamente em 1.16.5; cada comportamento precisa ser reimplementado em código Forge 1.16.5, validando dependências e efeitos.
- Este relatório é inventário estático do ZIP. Não comprova funcionamento dentro do Minecraft.

## Inventário dos 118 arquivos de definição

- `U_celestialsapien.json` — Celestialsapien; 36 habilidades.
- `U_celestialsapien_new.json` — Celestialsapien; 14 habilidades.
- `U_celestialsapien_omnitrix.json` — Celestialsapien; 13 habilidades.
- `U_galvanic_mechamorph.json` — Galvanic Mechamorph; 10 habilidades.
- `aerophibian.json` — Aerophibian; 16 habilidades.
- `aerophibian_switch.json` — Switch; 17 habilidades.
- `amperi.json` — Amperi; 14 habilidades.
- `amperi_x.json` — Amperi; 9 habilidades.
- `amperi_x_minus.json` — Amperi; 9 habilidades.
- `amperi_z.json` — Amperi; 9 habilidades.
- `amperi_z_minus.json` — Amperi; 9 habilidades.
- `ap_ball_form.json` — Arburian Pelarota; 21 habilidades.
- `appoplexian.json` — Appoplexian; 18 habilidades.
- `appoplexian_switch.json` — Switch; 17 habilidades.
- `arachnichimp.json` — Arachnichimp; 16 habilidades.
- `arachnichimp_switch.json` — Switch; 17 habilidades.
- `arburian_pelarota.json` — Arburian Pelarota; 12 habilidades.
- `arburian_pelarota_switch.json` — Switch; 17 habilidades.
- `asgardian.json` — Asgardian; 18 habilidades.
- `biosovortian.json` — Biosovortian; 17 habilidades.
- `biosovortian_switch.json` — Switch; 17 habilidades.
- `celestialsapien.json` — Celestialsapien; 36 habilidades.
- `celestialsapien_new.json` — Celestialsapien; 14 habilidades.
- `celestialsapien_omnitrix.json` — Celestialsapien; 12 habilidades.
- `cerebrocrustacean.json` — Cerebrocrustacean; 17 habilidades.
- `cerebrocrustacean_switch.json` — Switch; 17 habilidades.
- `chronosapien.json` — Chronosapien; 13 habilidades.
- `citrakayah.json` — Citrakayah; 14 habilidades.
- `crystalsapien.json` — Crystalsapien; 23 habilidades.
- `crystalsapien_switch.json` — Switch; 19 habilidades.
- `ectonurite_switch.json` — Switch; 19 habilidades.
- `ectonurite_true.json` — Ectonurite; 28 habilidades.
- `florauna.json` — Florauna; 22 habilidades.
- `galvan.json` — Galvan; 14 habilidades.
- `galvanic_mechamorph_dispenser.json` — Galvanic Mechamorph Dispenser; 15 habilidades.
- `galvanic_mechamorph_furnace.json` — Galvanic Mechamorph Furnace; 20 habilidades.
- `galvanic_mechamorph_golem.json` — Galvanic Mechamorph; 24 habilidades.
- `galvanic_mechamorph_jukebox.json` — Galvanic Mechamorph Jukebox; 15 habilidades.
- `geochelone_aerio.json` — Geochelone Aerio; 12 habilidades.
- `kineceleran.json` — Kineceleran; 23 habilidades.
- `kree.json` — Kree; 16 habilidades.
- `kryptonian.json` — Kryptonian; 22 habilidades.
- `lepidopterran.json` — Lepidopterran; 15 habilidades.
- `loboan.json` — Loboan; 17 habilidades.
- `merlinisapien.json` — Merlinisapien; 11 habilidades.
- `methanosian.json` — Methanosian; 22 habilidades.
- `methanosian_switch.json` — Switch; 17 habilidades.
- `murk_gourmand.json` — Murk Gourmand; 16 habilidades.
- `murk_gourmand_switch.json` — Switch; 17 habilidades.
- `nanomech.json` — Human/Chip Hybrid; 14 habilidades.
- `nanomech_switch.json` — Switch; 17 habilidades.
- `necrofriggian.json` — Necrofriggian; 24 habilidades.
- `necrofriggian_switch.json` — Switch; 17 habilidades.
- `nosedeenian.json` — Nosedeenian; 14 habilidades.
- `nosedeenian_x.json` — Nosedeenian; 8 habilidades.
- `nosedeenian_x_minus.json` — Nosedeenian; 8 habilidades.
- `nosedeenian_z.json` — Nosedeenian; 8 habilidades.
- `nosedeenian_z_minus.json` — Nosedeenian; 8 habilidades.
- `omnitrix_failsafe.json` — Failsafe; 5 habilidades.
- `opticoid.json` — Opticoid; 15 habilidades.
- `orishan.json` — Orishan; 19 habilidades.
- `oryctini.json` — Oryctini; 15 habilidades.
- `perk_gourmand.json` — Perk Gourmand; 14 habilidades.
- `petrosapien.json` — Petrosapien; 19 habilidades.
- `petrosapien_switch.json` — Switch; 17 habilidades.
- `piscciss_volan.json` — Piscciss Volan; 12 habilidades.
- `planchakule.json` — Planchakule; 11 habilidades.
- `polar_manzardill.json` — Polar Manzardill; 14 habilidades.
- `polymorph.json` — Polymorph; 23 habilidades.
- `polymorph_switch.json` — Switch; 17 habilidades.
- `prypiatosian_b.json` — Prypiatosian B; 19 habilidades.
- `prypiatosian_b_suit.json` — Prypatosian-B (Suit); 20 habilidades.
- `pyronite.json` — Pyronite; 24 habilidades.
- `pyronite_extinguished.json` — Pyronite; 12 habilidades.
- `recal_r.json` — Recalibrated Omnitrix; 3 habilidades.
- `recalibrated_destruct.json` — Recalibrated Omnitrix; 2 habilidades.
- `recalibrated_sub.json` — Recalibrated Omnitrix; 10 habilidades.
- `recalibratedomnitrix.json` — Recalibrated Omnitrix; 18 habilidades.
- `recalibratedomnitrix_master_selection.json` — Recalibrated Omnitrix; 20 habilidades.
- `recalibratedomnitrix_selection.json` — Recalibrated Omnitrix; 20 habilidades.
- `scan_mode.json` — Scan Mode; 3 habilidades.
- `sonorosian.json` — Sonorosian; 14 habilidades.
- `sonorosian_switch.json` — Switch; 17 habilidades.
- `sonorosianclone.json` — Sonorosian; 4 habilidades.
- `sphoeroid.json` — Sphoeroid; 10 habilidades.
- `splixson.json` — Splixson; 13 habilidades.
- `splixsonclone.json` — Splixson; 5 habilidades.
- `talpaedan.json` — Talpaedan; 15 habilidades.
- `tetramand.json` — Tetramand; 20 habilidades.
- `thep_khufan.json` — Thep Khufan; 21 habilidades.
- `tokustar.json` — To'kustar; 16 habilidades.
- `tokustar_switch.json` — Switch; 17 habilidades.
- `transform_af.json` — Transforming; 5 habilidades.
- `transform_human.json` — Transforming; 3 habilidades.
- `transform_os.json` — Transforming; 7 habilidades.
- `transform_ua.json` — Transforming; 5 habilidades.
- `transylian.json` — Transylian; 16 habilidades.
- `ul_ap_ball_form.json` — Arburian Pelarota; 21 habilidades.
- `ultimate_arachnichimp.json` — Ultimate Arachnichimp; 13 habilidades.
- `ultimate_arburian_pelarota.json` — Ultimate Arburian Pelarota; 10 habilidades.
- `ultimate_methanosian.json` — Ultimate Methanosian; 21 habilidades.
- `ultimate_necrofriggian.json` — Ultimate Necrofriggian; 18 habilidades.
- `ultimate_sonorosian.json` — Ultimate Sonorosian; 10 habilidades.
- `ultimate_tokustar.json` — Ultimate To'kustar; 16 habilidades.
- `ultimate_vaxasaurian.json` — Ultimate Vaxasaurian; 14 habilidades.
- `ultimate_vulpimancer.json` — Ultimate Vulpimancer; 18 habilidades.
- `ultimatrix.json` — Ultimatrix; 23 habilidades.
- `ultimatrix_1.json` — Ultimatrix; 15 habilidades.
- `ultimatrix_2.json` — Ultimatrix; 17 habilidades.
- `ultimatrix_3.json` — Ultimatrix; 14 habilidades.
- `ultimatrix_4.json` — Ultimatrix; 15 habilidades.
- `ultimatrix_5.json` — Ultimatrix; 13 habilidades.
- `ultimatrix_destruct.json` — Ultimatrix; 2 habilidades.
- `ultimatrix_r.json` — Ultimatrix; 3 habilidades.
- `ultimatrix_sub.json` — Ultimatrix; 13 habilidades.
- `vaxasaurian.json` — Vaxasaurian; 19 habilidades.
- `vaxasaurian_switch.json` — Switch; 17 habilidades.
- `vulpimancer.json` — Vulpimancer; 20 habilidades.
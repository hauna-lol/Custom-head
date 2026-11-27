# CustomHeads (Fabric 1.20.1, solo cliente)

Cambia, oculta o resetea **solo TU cabeza de equipamiento** (la cabeza/skull que llevas puesta).
Es visual y local: no toca a otros jugadores, ni el servidor, ni tu skin, ni tu equipamiento real.

## Comandos
* `/headswap set <skin>`  -> cambia tu cabeza.
* `/headswap hide [on|off]` -> oculta tu cabeza (sin argumento, alterna). Tambien hay una tecla en Controles > CustomHeads.
* `/headswap reset` -> vuelves a ver tu cabeza original.
* `/headswap status`, `/headswap folder`, `/headswap reload`.

## Formatos de `<skin>`
* Link de NameMC: `https://namemc.com/skin/543ab7b6c351ce7d` o `https://s.namemc.com/i/543ab7b6c351ce7d.png`
* URL directa a un PNG.
* Archivo tuyo: `file:miskin.png` (PNG 64x64 o 64x32 en `config/headswap/skins/`; `/headswap folder` muestra la ruta).
* Nick premium (su skin actual) o UUID.
* Hash o URL de textures.minecraft.net.

La cabeza se cambia solo cuando llevas una cabeza puesta (en creativo: `/give @s player_head`).
Se guarda en `config/headswap.json`. Compilar: `gradle build` (JDK 17) -> `build/libs/CustomHeads-1.20.1-Fabric.jar`.

# PUTXZ CILENT - Minecraft 1.21.11 (Fabric)

Project source for a client-side Fabric mod targeting Minecraft Java 1.21.11 and Java 21.

## Build
Run `gradle build` in this folder in an environment with internet access. The output should be under `build/libs/`.

## Current implementation status
- Right Shift opens the client panel.
- C temporarily zooms using the FOV setting; default multiplier 2x, panel cycles up to 5x.
- Particle setting can switch to Minimal/All.
- Shield HUD indicator checks the client-side item cooldown only. Servers that implement shield stun differently may not expose that state.
- Rail HUD counter counts minecarts within 16 blocks when looking at a rail; it is not a count of every cart on the entire rail network.
- Entity optimization toggle is currently a UI placeholder and does not yet change entity rendering.

This is source, not a compiled/installable JAR. It has not been compiled or tested in-game.

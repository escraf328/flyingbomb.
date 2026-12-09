# Flying Bomb (Desafío 3) – Forge 1.20.1

## Cómo compilarlo
1. Descarga el **Forge MDK 1.20.1** (47.x) desde https://files.minecraftforge.net y descomprímelo.
2. Borra la carpeta `src` del MDK y copia dentro la carpeta `src` de este proyecto.
3. Abre `gradle.properties` del MDK y pon:
   - `mod_id=flyingbomb`
   - `mod_name=Flying Bomb`
   - `mod_group_id=com.example.flyingbomb`
   - `mod_version=1.0.0`
4. Necesitas **Java 17**. En la carpeta del MDK ejecuta `gradlew build` (Windows) o `./gradlew build`.
5. El `.jar` queda en `build/libs/`. Cópialo a la carpeta `mods` de Minecraft 1.20.1 con Forge.

## Cómo usarlo
- `/summon flyingbomb:flying_bomb` o el huevo generador (pestaña de Spawn Eggs, creativo).
- La bomba te persigue (solo a jugadores en survival/aventura), se te pega en la cabeza y empieza a pitar.
- Pulsa **ESPACIO 15 veces** antes de 5 segundos para desactivarla. Si no, explota y te quita 7 corazones.

## Ajustes
Están al inicio de `entity/FlyingBombEntity.java`:
`REQUIRED_PRESSES` (15), `FUSE_TICKS` (100 = 5 s), `DAMAGE` (14 = 7 corazones), `ACCEL` (velocidad).

Para multijugador, el mod debe estar instalado en el servidor y en los clientes.

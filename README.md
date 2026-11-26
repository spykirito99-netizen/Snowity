# Snowity Mod (Forge 1.20.1) - Made by SpyKirito_99

## How to build
1. Download the official Forge MDK for 1.20.1 (47.2.0 or newer): https://files.minecraftforge.net/
2. Extract the MDK, then DELETE its `src/` folder.
3. Copy this project's `src/` folder into the MDK.
4. In `gradle.properties` set:  mod_id=snowity   mod_group_id=com.spykirito.snowity   mod_authors=SpyKirito_99
5. Run `gradlew build` (or `gradlew runClient` to test). The jar appears in `build/libs/`.
6. Put the jar into your `.minecraft/mods` folder (Forge 1.20.1, Java 17).

## How it works
- Main menu + world join show "Made by SpyKirito_99".
- On first join a Snowity Box appears 3 blocks in front of you.
- Right-click box -> it opens, snow bursts out, Snowity appears and gives you a gift.
- Right-click Snowity (every 30s) -> more gifts.
- Calm Snowity cannot be attacked (he just gets sad). Say mean words in chat near him (stupid, ugly, hate, trash...) -> he turns into a big red monster (2x size, 40 HP, 9 damage) and hunts/eats you.
- Edit the BAD_WORDS list in StartupHandler.java to add your own words.
- Creative tab: Snowity Box (Functional Blocks), Snowity Spawn Egg (Spawn Eggs).

- After 3 Minecraft days (72000 ticks, ~60 min real time) calm Snowity turns into the monster by himself. He warns you half a day before.

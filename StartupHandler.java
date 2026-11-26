package com.spykirito.snowity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Shows the credit when the world starts and places a Snowity Box in front of the player once. */
public class StartupHandler {
    private static final String KEY = "snowity_box_given";

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player instanceof ServerPlayer sp)) return;

        sp.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 20));
        sp.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("Made by SpyKirito_99").withStyle(ChatFormatting.AQUA)));
        sp.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("\u2744 Snowity Mod \u2744").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)));
        sp.sendSystemMessage(Component.literal("Snowity Mod - Made by SpyKirito_99")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));

        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(KEY)) return;
        persisted.putBoolean(KEY, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);

        Level level = player.level();
        BlockPos ahead = player.blockPosition().relative(player.getDirection(), 3);
        BlockPos spot = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ahead);
        if (level.getBlockState(spot).canBeReplaced() && !level.getBlockState(spot.below()).isAir()) {
            level.setBlock(spot, SnowityMod.SNOWITY_BOX.get().defaultBlockState(), 3);
            sp.sendSystemMessage(Component.literal("A mysterious box appeared nearby... right-click it!")
                    .withStyle(ChatFormatting.GREEN));
        } else {
            player.getInventory().add(new ItemStack(SnowityMod.SNOWITY_BOX_ITEM.get()));
            sp.sendSystemMessage(Component.literal("You received a Snowity Box! Place it and right-click it.")
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    // ---- Words that make Snowity sad -> angry. Add your own words to this list! ----
    private static final Pattern BAD_WORDS = Pattern.compile(
            "\\b(stupid|ugly|idiot|dumb|hate|trash|loser|useless|worthless|suck|sucks|bad|fat|noob|"
          + "moron|annoying|boring|weak|garbage|fool|damn|crap|shut up|go away|kill you|die)\\b");

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String text = event.getRawText().toLowerCase(Locale.ROOT);
        if (!BAD_WORDS.matcher(text).find()) return;

        // chat can arrive off the main thread, so run on the server thread
        player.getServer().execute(() -> {
            var snowitys = player.level().getEntitiesOfClass(SnowityEntity.class,
                    player.getBoundingBox().inflate(24.0D), e -> !e.isMonster());
            for (SnowityEntity snowity : snowitys) {
                snowity.becomeMonster(player);
            }
        });
    }
}

package com.spykirito.snowity.client;

import com.spykirito.snowity.SnowityMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ClientModEvents {

    @Mod.EventBusSubscriber(modid = SnowityMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
            e.registerLayerDefinition(SnowityModel.LAYER, SnowityModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(SnowityMod.SNOWITY.get(), SnowityRenderer::new);
        }
    }

    /** Draws the credit on the main menu as soon as the game starts. */
    @Mod.EventBusSubscriber(modid = SnowityMod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void titleScreen(ScreenEvent.Render.Post e) {
            if (e.getScreen() instanceof TitleScreen) {
                GuiGraphics g = e.getGuiGraphics();
                g.drawString(Minecraft.getInstance().font,
                        "\u2744 Snowity Mod - Made by SpyKirito_99", 4, 4, 0x55FFFF);
            }
        }
    }
}

package com.spykirito.snowity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.spykirito.snowity.SnowityEntity;
import com.spykirito.snowity.SnowityMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SnowityRenderer extends MobRenderer<SnowityEntity, SnowityModel<SnowityEntity>> {
    private static final ResourceLocation CALM = new ResourceLocation(SnowityMod.MODID, "textures/entity/snowity.png");
    private static final ResourceLocation ANGRY = new ResourceLocation(SnowityMod.MODID, "textures/entity/snowity_monster.png");

    public SnowityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SnowityModel<>(ctx.bakeLayer(SnowityModel.LAYER)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(SnowityEntity e) {
        return e.isMonster() ? ANGRY : CALM;
    }

    @Override
    protected void scale(SnowityEntity e, PoseStack ps, float partialTick) {
        if (e.isMonster()) ps.scale(2.0F, 2.0F, 2.0F);
    }
}

package com.dustlimit;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DustLimit.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation SKIN =
            new ResourceLocation(DustLimit.ID, "textures/entity/salt_raider.png");

    private static final ResourceLocation BARON_SKIN =
            new ResourceLocation(DustLimit.ID, "textures/entity/salt_baron.png");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DustLimit.THROWN_DYNAMITE.get(),
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(DustLimit.BARON.get(), ctx ->
                new HumanoidMobRenderer<SaltBaron, HumanoidModel<SaltBaron>>(
                        ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.8F) {
                    @Override
                    public ResourceLocation getTextureLocation(SaltBaron b) { return BARON_SKIN; }

                    @Override
                    protected void scale(SaltBaron b, PoseStack pose, float partial) {
                        pose.scale(1.5F, 1.5F, 1.5F);
                    }

                    // анимация: босс поднимается из-под земли
                    @Override
                    public void render(SaltBaron b, float yaw, float partial, PoseStack pose,
                                       MultiBufferSource buffers, int light) {
                        pose.pushPose();
                        pose.translate(0, -2.9F * b.rising() / SaltBaron.EMERGE, 0);
                        super.render(b, yaw, partial, pose, buffers, light);
                        pose.popPose();
                    }
                });
        e.registerEntityRenderer(DustLimit.RAIDER.get(), ctx ->
                new HumanoidMobRenderer<SaltRaider, HumanoidModel<SaltRaider>>(
                        ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(SaltRaider r) { return SKIN; }
                });
    }
}

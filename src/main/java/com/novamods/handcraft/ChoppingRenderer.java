package com.novamods.handcraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class ChoppingRenderer implements BlockEntityRenderer<ChoppingBlockEntity> {
    private final ItemRenderer items;

    public ChoppingRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(ChoppingBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (be.log.isEmpty()) return;
        float age = be.getLevel().getGameTime() - be.lastHit + partial;
        if (be.hits >= ChoppingBlockEntity.HITS_NEEDED) {
            float open = Mth.clamp(age / 12f, 0f, 1f);
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                pose.translate(0.5 + side * (0.13 + 0.25 * open), 0.8 - 0.18 * open, 0.5);
                pose.mulPose(Axis.ZP.rotationDegrees(-side * 90 * open));
                pose.scale(0.25f, 0.6f, 0.5f);
                draw(be, pose, buffer, light);
                pose.popPose();
            }
        } else {
            float shake = age < 8 ? Mth.sin(age * 2.5f) * (8 - age) : 0;
            pose.pushPose();
            pose.translate(0.5, 0.8, 0.5);
            pose.mulPose(Axis.ZP.rotationDegrees(shake));
            pose.scale(0.5f, 0.6f, 0.5f);
            draw(be, pose, buffer, light);
            pose.popPose();
        }
    }

    private void draw(ChoppingBlockEntity be, PoseStack pose, MultiBufferSource buffer, int light) {
        items.renderStatic(be.log, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffer, be.getLevel(), 0);
    }
}

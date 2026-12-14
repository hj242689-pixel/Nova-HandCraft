package com.novamods.handcraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChoppingRenderer implements BlockEntityRenderer<ChoppingBlockEntity> {
    private final ItemRenderer items;

    public ChoppingRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(ChoppingBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (be.log.isEmpty()) return;
        float age = be.getLevel().getGameTime() - be.lastHit + partial;
        boolean split = be.hits >= ChoppingBlockEntity.HITS_NEEDED;
        float fall = split ? Mth.clamp((age - 7f) / 10f, 0f, 1f) : 0f;
        fall = fall * fall;
        float gap = 0.015f * be.hits;
        float shake = be.hits > 0 && !split && age > 7 && age < 14 ? Mth.sin(age * 3f) * (14 - age) * 0.8f : 0f;

        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(0.5 + side * (0.25 + gap), 0.5, 0.5);
            pose.mulPose(Axis.ZP.rotationDegrees(-side * 90 * fall + shake));
            pose.translate(-side * 0.125, 0.4, 0);
            pose.scale(0.25f, 0.8f, 0.5f);
            draw(be, be.log, pose, buffer, light);
            pose.popPose();
        }

        if (be.hits > 0 && age < 12) {
            float angle;
            if (age < 4) angle = -50f * (age / 4f);
            else if (age < 7) angle = -50f + 145f * ((age - 4f) / 3f);
            else angle = 95f;

            float yaw = Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
            pose.translate(0.45, 1.35, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(angle));
            pose.translate(0, 0.45, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(45));
            pose.scale(0.9f, 0.9f, 0.9f);
            draw(be, new ItemStack(Items.IRON_AXE), pose, buffer, light);
            pose.popPose();
        }
    }

    private void draw(ChoppingBlockEntity be, ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light) {
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffer, be.getLevel(), 0);
    }
}

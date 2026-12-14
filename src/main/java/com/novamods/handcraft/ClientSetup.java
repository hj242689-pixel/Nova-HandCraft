package com.novamods.handcraft;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HandCraft.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HandCraft.CHOPPING_ENTITY.get(), ChoppingRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("side_axe", (gui, graphics, partial, width, height) -> draw(graphics, partial, width, height));
    }

    private static void draw(GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!(mc.hitResult instanceof BlockHitResult hit)) return;
        if (!(mc.level.getBlockEntity(hit.getBlockPos()) instanceof ChoppingBlockEntity be)) return;

        String hint;
        if (be.log.isEmpty()) hint = "Put a log on the block";
        else if (be.hits >= ChoppingBlockEntity.HITS_NEEDED) hint = "Right-click to collect your planks";
        else hint = "Swing your axe!  " + be.hits + "/" + ChoppingBlockEntity.HITS_NEEDED;
        g.drawCenteredString(mc.font, hint, width / 2, height / 2 + 40, 0xFFE7A0);

        ItemStack axe = ItemStack.EMPTY;
        for (ItemStack stack : mc.player.getInventory().items) {
            if (stack.getItem() instanceof AxeItem) { axe = stack; break; }
        }
        if (mc.player.getMainHandItem().getItem() instanceof AxeItem) axe = mc.player.getMainHandItem();
        if (axe.isEmpty()) return;

        float time = mc.player.tickCount + partial;
        int x = width / 6;
        int y = height / 2 + (int) (Mth.sin(time / 8f) * 6);
        for (int i = 0; i < 28; i++) {
            float a = i / 28f * Mth.TWO_PI + time / 60f;
            int dx = x + (int) (Mth.cos(a) * 42);
            int dy = y + (int) (Mth.sin(a) * 42);
            g.fill(dx, dy, dx + 2, dy + 2, 0xCCFFE7A0);
        }
        float swing = mc.player.getAttackAnim(partial);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(Mth.sin(time / 12f) * 8 - Mth.sin(swing * Mth.PI) * 100));
        g.pose().scale(4f, 4f, 1f);
        g.renderItem(axe, -8, -8);
        g.pose().popPose();
    }
}

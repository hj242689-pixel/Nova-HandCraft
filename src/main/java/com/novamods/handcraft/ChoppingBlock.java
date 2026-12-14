package com.novamods.handcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraftforge.registries.ForgeRegistries;

public class ChoppingBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 8, 15);

    public ChoppingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChoppingBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ChoppingBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (be.log.isEmpty()) {
            if (!held.is(ItemTags.LOGS)) return InteractionResult.PASS;
            if (!level.isClientSide) {
                be.log = held.copyWithCount(1);
                be.hits = 0;
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1f, 1f);
                be.sync();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (be.hits >= ChoppingBlockEntity.HITS_NEEDED) {
            if (!level.isClientSide) {
                popResource(level, pos.above(), new ItemStack(planksFor(be.log), 6));
                be.log = ItemStack.EMPTY;
                be.hits = 0;
                be.sync();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.getItem() instanceof AxeItem) {
            if (!level.isClientSide) {
                be.hits++;
                be.lastHit = level.getGameTime();
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1f, 0.8f + be.hits * 0.15f);
                ((ServerLevel) level).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()),
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.2, 0.2, 0.2, 0.05);
                be.sync();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private static Item planksFor(ItemStack log) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(log.getItem());
        String name = id.getPath().replace("stripped_", "")
                .replaceAll("_(log|wood|stem|hyphae)$", "");
        if (name.equals("bamboo_block")) name = "bamboo";
        Item planks = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.getNamespace(), name + "_planks"));
        return planks == null || planks == Items.AIR ? Items.OAK_PLANKS : planks;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ChoppingBlockEntity be && !be.log.isEmpty()) {
            popResource(level, pos, be.log);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}

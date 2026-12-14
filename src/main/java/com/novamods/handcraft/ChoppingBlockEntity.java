package com.novamods.handcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChoppingBlockEntity extends BlockEntity {
    public static final int HITS_NEEDED = 3;
    public ItemStack log = ItemStack.EMPTY;
    public int hits;
    public long lastHit;

    public ChoppingBlockEntity(BlockPos pos, BlockState state) {
        super(HandCraft.CHOPPING_ENTITY.get(), pos, state);
    }

    public void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Log", log.save(new CompoundTag()));
        tag.putInt("Hits", hits);
        tag.putLong("LastHit", lastHit);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        log = ItemStack.of(tag.getCompound("Log"));
        hits = tag.getInt("Hits");
        lastHit = tag.getLong("LastHit");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

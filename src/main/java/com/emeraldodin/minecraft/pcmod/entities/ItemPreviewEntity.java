package com.emeraldodin.minecraft.pcmod.entities;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ItemPreviewEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> PREVIEWED_STACK =
            SynchedEntityData.defineId(ItemPreviewEntity.class, EntityDataSerializers.ITEM_STACK);

    public ItemPreviewEntity(EntityType<? extends ItemPreviewEntity> type, Level level) {
        super(type, level);
    }

    public ItemPreviewEntity(Level level, double x, double y, double z, ItemStack stack) {
        this(EntityList.ITEM_PREVIEW, level);
        this.setPos(x, y, z);
        this.getEntityData().set(PREVIEWED_STACK, stack);
    }

    public ItemPreviewEntity(Level level, double x, double y, double z) {
        this(EntityList.ITEM_PREVIEW, level);
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            if (this != PCModClient.thePreviewEntity) {
                this.discard();
            }
        } else {
            this.discard();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    public void setItem(ItemStack is) {
        this.getEntityData().set(PREVIEWED_STACK, is);
    }

    public ItemStack getPreviewedItemStack() {
        return this.getEntityData().get(PREVIEWED_STACK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PREVIEWED_STACK, new ItemStack(Items.REDSTONE_BLOCK));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        input.read("Item", ItemStack.CODEC)
                .ifPresent(stack -> this.getEntityData().set(PREVIEWED_STACK, stack));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        ItemStack stack = this.getEntityData().get(PREVIEWED_STACK);
        if (!stack.isEmpty()) {
            output.store("Item", ItemStack.CODEC, stack);
        }
    }
}

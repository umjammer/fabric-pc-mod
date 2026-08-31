package com.emeraldodin.minecraft.pcmod.entities;

import com.emeraldodin.minecraft.pcmod.client.PCModClient;
import com.emeraldodin.minecraft.pcmod.item.ItemList;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class FlatScreenEntity extends Entity {
    private static final EntityDataAccessor<Float> LOOK_AT_POS_X =
            SynchedEntityData.defineId(FlatScreenEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LOOK_AT_POS_Y =
            SynchedEntityData.defineId(FlatScreenEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LOOK_AT_POS_Z =
            SynchedEntityData.defineId(FlatScreenEntity.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<String> OWNER_UUID =
            SynchedEntityData.defineId(FlatScreenEntity.class, EntityDataSerializers.STRING);

    public FlatScreenEntity(EntityType<? extends FlatScreenEntity> type, Level level) {
        super(type, level);
    }

    public FlatScreenEntity(Level level, double x, double y, double z) {
        this(EntityList.FLATSCREEN, level);
        this.setPos(x, y, z);
    }

    public FlatScreenEntity(Level level, double x, double y, double z, Vec3 lookAt, String uuid) {
        this(EntityList.FLATSCREEN, level);
        this.setPos(x, y, z);
        this.getEntityData().set(LOOK_AT_POS_X, (float) lookAt.x);
        this.getEntityData().set(LOOK_AT_POS_Y, (float) lookAt.y);
        this.getEntityData().set(LOOK_AT_POS_Z, (float) lookAt.z);
        this.getEntityData().set(OWNER_UUID, uuid);
    }

    public Vec3 getLookAtPos() {
        return new Vec3(this.getEntityData().get(LOOK_AT_POS_X),
                this.getEntityData().get(LOOK_AT_POS_Y),
                this.getEntityData().get(LOOK_AT_POS_Z));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LOOK_AT_POS_X, 0f);
        builder.define(LOOK_AT_POS_Y, 0f);
        builder.define(LOOK_AT_POS_Z, 0f);
        builder.define(OWNER_UUID, "");
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.getEntityData().set(LOOK_AT_POS_X, input.getFloatOr("LookAtX", 0f));
        this.getEntityData().set(LOOK_AT_POS_Y, input.getFloatOr("LookAtY", 0f));
        this.getEntityData().set(LOOK_AT_POS_Z, input.getFloatOr("LookAtZ", 0f));
        this.getEntityData().set(OWNER_UUID, input.getStringOr("Owner", ""));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putFloat("LookAtX", this.getEntityData().get(LOOK_AT_POS_X));
        output.putFloat("LookAtY", this.getEntityData().get(LOOK_AT_POS_Y));
        output.putFloat("LookAtZ", this.getEntityData().get(LOOK_AT_POS_Z));
        output.putString("Owner", this.getEntityData().get(OWNER_UUID));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitPos) {
        if (!player.level().isClientSide()) {
            if (player.isShiftKeyDown()) {
                this.discard();
                player.level().addFreshEntity(new ItemEntity(player.level(),
                        this.getX(), this.getY(), this.getZ(),
                        new ItemStack(ItemList.ITEM_FLATSCREEN)));
            }
        } else {
            // the client renders its own VNC session on every screen, so opening it is not
            // tied to the owner uuid - which is not stable across logins anyway
            if (PCModClient.isOnClient && !player.isShiftKeyDown()) {
                PCModClient.openPCFocusGUI();
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        // scenery: the screen never moves, so it deliberately skips Entity#baseTick
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** Breaking the screen (left click) removes it and gives the item back. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isRemoved() || this.isInvulnerableToBase(source)) {
            return false;
        }
        this.markHurt();
        this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
        boolean creative = source.getEntity() instanceof Player player && player.hasInfiniteMaterials();
        if (!creative) {
            this.spawnAtLocation(level, new ItemStack(ItemList.ITEM_FLATSCREEN));
        }
        this.discard();
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ItemList.ITEM_FLATSCREEN);
    }

    public String getOwnerUUID() {
        return this.getEntityData().get(OWNER_UUID);
    }
}

package com.emeraldodin.minecraft.pcmod.item;

import com.emeraldodin.minecraft.pcmod.entities.FlatScreenEntity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FlatScreenItem extends Item {
    private final SoundEvent placeSound;

    public FlatScreenItem(Properties properties, SoundEvent placeSound) {
        super(properties);
        this.placeSound = placeSound;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        HitResult hr = user.pick(5, 0f, false);
        Vec3 hit = hr.getLocation();

        if (!level.isClientSide()) {
            user.getItemInHand(hand).shrink(1);
            level.addFreshEntity(new FlatScreenEntity(level, hit.x, hit.y, hit.z,
                    new Vec3(user.getX(), hit.y, user.getZ()), user.getUUID().toString()));
        } else {
            level.playSound(user, hit.x, hit.y, hit.z, placeSound, SoundSource.BLOCKS, 1, 1);
        }

        return InteractionResult.SUCCESS;
    }
}

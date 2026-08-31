package com.emeraldodin.minecraft.pcmod.entities;

import com.emeraldodin.minecraft.pcmod.main.PCMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class EntityList {
	public static final ResourceKey<EntityType<?>> FLATSCREEN_KEY = ResourceKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(PCMod.MODID, "flat_screen"));
	public static final ResourceKey<EntityType<?>> ITEM_PREVIEW_KEY = ResourceKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(PCMod.MODID, "item_preview"));

	public static EntityType<ItemPreviewEntity> ITEM_PREVIEW;
	public static EntityType<FlatScreenEntity> FLATSCREEN;

	public static void init() {
		FLATSCREEN = Registry.register(BuiltInRegistries.ENTITY_TYPE, FLATSCREEN_KEY,
				EntityType.Builder.<FlatScreenEntity>of(FlatScreenEntity::new, MobCategory.MISC)
						.sized(0.8f, 0.8f)
						// the old trackRangeBlocks(60) - clientTrackingRange is in chunks
						.clientTrackingRange(4)
						.updateInterval(2)
						.build(FLATSCREEN_KEY));
		ITEM_PREVIEW = Registry.register(BuiltInRegistries.ENTITY_TYPE, ITEM_PREVIEW_KEY,
				EntityType.Builder.<ItemPreviewEntity>of(ItemPreviewEntity::new, MobCategory.MISC)
						.sized(1, 1)
						.clientTrackingRange(4)
						.updateInterval(2)
						.build(ITEM_PREVIEW_KEY));
	}
}

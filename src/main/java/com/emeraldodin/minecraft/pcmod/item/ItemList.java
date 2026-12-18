package com.emeraldodin.minecraft.pcmod.item;

import com.emeraldodin.minecraft.pcmod.main.PCMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;


public class ItemList {
    public static final ResourceKey<Item> FLATSCREEN_KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(PCMod.MODID, "flatscreen"));

    public static final FlatScreenItem ITEM_FLATSCREEN =
            new FlatScreenItem(new Item.Properties().setId(FLATSCREEN_KEY),
                    SoundEvents.METAL.placeSound().orElseThrow().value());

    public static void init() {
        Registry.register(BuiltInRegistries.ITEM, FLATSCREEN_KEY, ITEM_FLATSCREEN);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.accept(ITEM_FLATSCREEN));
    }
}

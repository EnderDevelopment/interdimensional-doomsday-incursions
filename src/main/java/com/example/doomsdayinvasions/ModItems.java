package com.example.doomsdayinvasions;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Item NETHER_STAR_BOMB = register("nether_star_bomb",
            new Item.Properties().stacksTo(16));
    public static final Item BEACON_LASER = register("beacon_laser",
            new Item.Properties().stacksTo(1).durability(64));
    public static final Item FUSION_CORE = register("fusion_core",
            new Item.Properties().stacksTo(1));
    public static final Item INCURSION_BEACON = register("incursion_beacon",
            new Item.Properties().stacksTo(64));

    private ModItems() {
    }

    private static Item register(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(DoomsdayMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }

    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
            output.accept(NETHER_STAR_BOMB);
            output.accept(BEACON_LASER);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FUSION_CORE);
            output.accept(INCURSION_BEACON);
        });
    }
}

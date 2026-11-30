package com.helimod.registry;

import com.helimod.HeliMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HeliMod.MODID);

    // Spawn egg colors: olive green + light gray
    public static final RegistryObject<Item> HELI_SPAWN_EGG = ITEMS.register("heli_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HELI, 0x4A5A3C, 0xC8C8C8, new Item.Properties()));
}

package com.helimod.registry;

import com.helimod.HeliMod;
import com.helimod.entity.HeliEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HeliMod.MODID);

    public static final RegistryObject<EntityType<HeliEntity>> HELI = ENTITY_TYPES.register("heli",
            () -> EntityType.Builder.of(HeliEntity::new, MobCategory.CREATURE)
                    .sized(2.4F, 2.0F)
                    .clientTrackingRange(10)
                    .build("heli"));
}

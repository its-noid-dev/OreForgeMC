package com.oreforge;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, OreForge.MOD_ID);

    public static final Supplier<DataComponentType<PickaxeStats>> STATS = COMPONENTS.register("stats",
            () -> DataComponentType.<PickaxeStats>builder()
                    .persistent(PickaxeStats.CODEC)
                    .networkSynchronized(PickaxeStats.STREAM_CODEC)
                    .build());
}
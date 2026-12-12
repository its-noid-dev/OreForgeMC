package com.oreforge;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OreForge.MOD_ID);

    public static final Supplier<BlockEntityType<OreForgeBlockEntity>> OREFORGE = BLOCK_ENTITIES.register("oreforge",
            () -> BlockEntityType.Builder.of(OreForgeBlockEntity::new, ModBlocks.OREFORGE.get()).build(null));
}
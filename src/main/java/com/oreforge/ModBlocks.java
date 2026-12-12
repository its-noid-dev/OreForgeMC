package com.oreforge;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OreForge.MOD_ID);

    public static final DeferredBlock<OreForgeBlock> OREFORGE = BLOCKS.registerBlock("oreforge", OreForgeBlock::new,
            BlockBehaviour.Properties.of().strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredBlock<Block> COBALT_ORE = ore("cobalt_ore", 3.0F, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_COBALT_ORE = ore("deepslate_cobalt_ore", 4.5F, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> SAPPHIRE_ORE = ore("sapphire_ore", 3.0F, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_SAPPHIRE_ORE = ore("deepslate_sapphire_ore", 4.5F, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> RUBY_ORE = ore("ruby_ore", 3.0F, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = ore("deepslate_ruby_ore", 4.5F, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> DEEPSLATE_TITANIUM_ORE = ore("deepslate_titanium_ore", 6.0F, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> PLATINUM_ORE = ore("platinum_ore", 5.0F, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_PLATINUM_ORE = ore("deepslate_platinum_ore", 7.0F, SoundType.DEEPSLATE);

    private static DeferredBlock<Block> ore(String name, float hardness, SoundType sound) {
        return BLOCKS.registerBlock(name, Block::new,
                BlockBehaviour.Properties.of().strength(hardness, 3.0F).requiresCorrectToolForDrops().sound(sound));
    }
}
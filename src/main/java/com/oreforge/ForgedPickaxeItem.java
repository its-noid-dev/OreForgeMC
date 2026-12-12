package com.oreforge;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

public class ForgedPickaxeItem extends Item {
    private static final int USES_PER_POINT = 25;
    private static final TagKey<Block> NEEDS_RUBY_STRENGTH = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(OreForge.MOD_ID, "needs_ruby_strength"));

    public ForgedPickaxeItem(Properties properties) {
        super(properties.durability(1));
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        PickaxeStats stats = stack.get(ModComponents.STATS.get());
        return stats == null ? 1 : stats.durability() * USES_PER_POINT;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        PickaxeStats stats = stack.get(ModComponents.STATS.get());
        if (stats == null || !state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return 1.0F;
        }
        return 2.0F + stats.speed() * 0.2F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        PickaxeStats stats = stack.get(ModComponents.STATS.get());
        return stats != null && state.is(BlockTags.MINEABLE_WITH_PICKAXE) && stats.strength() >= requiredStrength(state);
    }

    private static int requiredStrength(BlockState state) {
        if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) {
            return 70;
        }
        if (state.is(NEEDS_RUBY_STRENGTH)) {
            return 30;
        }
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return 50;
        }
        if (state.is(BlockTags.NEEDS_IRON_TOOL)) {
            return 20;
        }
        if (state.is(BlockTags.NEEDS_STONE_TOOL)) {
            return 10;
        }
        return 0;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        PickaxeStats stats = stack.get(ModComponents.STATS.get());
        if (stats == null) {
            return;
        }
        tooltip.add(Component.translatable("tooltip.oreforge.strength", stats.strength()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.oreforge.speed", stats.speed()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.oreforge.durability", stats.durability() * USES_PER_POINT).withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.oreforge.materials").withStyle(ChatFormatting.GRAY));
        for (PickaxeStats.Part part : stats.parts()) {
            tooltip.add(Component.literal(" " + part.count() + "x ").append(part.item().getDescription()).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
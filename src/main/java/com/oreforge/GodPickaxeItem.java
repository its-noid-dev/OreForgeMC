package com.oreforge;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.state.BlockState;

public class GodPickaxeItem extends Item {
    public GodPickaxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 30;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return 10000.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.oreforge.god_mine").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.oreforge.god_unbreakable").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.oreforge.god_lore").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
    }
}
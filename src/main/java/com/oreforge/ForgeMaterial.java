package com.oreforge;

import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public record ForgeMaterial(int strength, int speed, int durability) {
    private static final Map<Item, ForgeMaterial> MATERIALS = Map.ofEntries(
            Map.entry(Items.COAL, new ForgeMaterial(1, 1, 1)),
            Map.entry(Items.COPPER_INGOT, new ForgeMaterial(1, 2, 2)),
            Map.entry(Items.IRON_INGOT, new ForgeMaterial(2, 2, 4)),
            Map.entry(Items.GOLD_INGOT, new ForgeMaterial(1, 5, 1)),
            Map.entry(Items.DIAMOND, new ForgeMaterial(5, 2, 5)),
            Map.entry(Items.NETHERITE_INGOT, new ForgeMaterial(7, 4, 8)),
            Map.entry(ModItems.COBALT_INGOT.get(), new ForgeMaterial(2, 7, 2)),
            Map.entry(ModItems.TITANIUM_INGOT.get(), new ForgeMaterial(4, 2, 9)),
            Map.entry(ModItems.RUBY.get(), new ForgeMaterial(8, 2, 3)),
            Map.entry(ModItems.SAPPHIRE.get(), new ForgeMaterial(3, 5, 6)),
            Map.entry(ModItems.PLATINUM_INGOT.get(), new ForgeMaterial(6, 6, 7)));

    public static ForgeMaterial get(ItemStack stack) {
        return MATERIALS.get(stack.getItem());
    }

    public static int total(ItemStack stack, ToIntFunction<ForgeMaterial> stat) {
        ForgeMaterial material = get(stack);
        return material == null ? 0 : stat.applyAsInt(material) * stack.getCount();
    }
}
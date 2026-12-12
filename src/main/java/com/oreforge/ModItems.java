package com.oreforge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OreForge.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OreForge.MOD_ID);

    public static final DeferredItem<Item> PICKAXE_BASE = ITEMS.registerSimpleItem("pickaxe_base", new Item.Properties().stacksTo(16));
    public static final DeferredItem<ForgedPickaxeItem> FORGED_PICKAXE = ITEMS.registerItem("forged_pickaxe", ForgedPickaxeItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<GodPickaxeItem> GOD_PICKAXE = ITEMS.registerItem("god_pickaxe", GodPickaxeItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<Item> RAW_COBALT = ITEMS.registerSimpleItem("raw_cobalt");
    public static final DeferredItem<Item> RAW_TITANIUM = ITEMS.registerSimpleItem("raw_titanium");
    public static final DeferredItem<Item> RAW_PLATINUM = ITEMS.registerSimpleItem("raw_platinum");
    public static final DeferredItem<Item> COBALT_INGOT = ITEMS.registerSimpleItem("cobalt_ingot");
    public static final DeferredItem<Item> TITANIUM_INGOT = ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> PLATINUM_INGOT = ITEMS.registerSimpleItem("platinum_ingot");
    public static final DeferredItem<Item> RUBY = ITEMS.registerSimpleItem("ruby");
    public static final DeferredItem<Item> SAPPHIRE = ITEMS.registerSimpleItem("sapphire");

    static {
        ITEMS.registerSimpleBlockItem(ModBlocks.OREFORGE);
        ITEMS.registerSimpleBlockItem(ModBlocks.COBALT_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_COBALT_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.SAPPHIRE_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_SAPPHIRE_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.RUBY_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_RUBY_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TITANIUM_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.PLATINUM_ORE);
        ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_PLATINUM_ORE);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> OREFORGE_TAB = TABS.register("oreforge", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oreforge"))
            .icon(() -> PICKAXE_BASE.get().getDefaultInstance())
            .displayItems((parameters, output) -> ITEMS.getEntries().stream()
                    .filter(entry -> !entry.getId().equals(FORGED_PICKAXE.getId()) && !entry.getId().equals(GOD_PICKAXE.getId()))
                    .forEach(entry -> output.accept(entry.get())))
            .build());
}
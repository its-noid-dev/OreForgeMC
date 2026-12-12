package com.oreforge;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, OreForge.MOD_ID);

    public static final Supplier<MenuType<OreForgeMenu>> OREFORGE = MENUS.register("oreforge",
            () -> IMenuTypeExtension.create(OreForgeMenu::new));
}
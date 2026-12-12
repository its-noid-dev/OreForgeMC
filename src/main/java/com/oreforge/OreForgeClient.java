package com.oreforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = OreForge.MOD_ID, dist = Dist.CLIENT)
public class OreForgeClient {
    public OreForgeClient(IEventBus modEventBus) {
        modEventBus.addListener(this::registerScreens);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.OREFORGE.get(), OreForgeScreen::new);
    }
}
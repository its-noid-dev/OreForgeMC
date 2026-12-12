package com.oreforge;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class OreForgeScreen extends AbstractContainerScreen<OreForgeMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(OreForge.MOD_ID, "textures/gui/oreforge.png");
    private static final ResourceLocation PROGRESS = ResourceLocation.fromNamespaceAndPath(OreForge.MOD_ID, "textures/gui/progress.png");

    private Button forgeButton;

    public OreForgeScreen(OreForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        forgeButton = addRenderableWidget(Button.builder(Component.translatable("button.oreforge.forge"),
                        button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
                .bounds(leftPos + 106, topPos + 54, 36, 14)
                .build());
        forgeButton.active = menu.canForge();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        forgeButton.active = menu.canForge();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);

        int width = menu.getProgress() * 24 / OreForgeBlockEntity.FORGE_TIME;
        graphics.blit(PROGRESS, leftPos + 112, topPos + 35, 0, 0, width, 16, 24, 16);

        if (menu.canForge()) {
            int x = leftPos + 148;
            int y = topPos + 35;
            graphics.renderFakeItem(new ItemStack(ModItems.FORGED_PICKAXE.get()), x, y);
            graphics.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, 0x30FFFFFF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0x35D6E8, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xC8CDD6, false);

        int strength = ForgeMaterial.total(menu.getSlot(1).getItem(), ForgeMaterial::strength);
        int speed = ForgeMaterial.total(menu.getSlot(2).getItem(), ForgeMaterial::speed);
        int durability = ForgeMaterial.total(menu.getSlot(3).getItem(), ForgeMaterial::durability);

        graphics.drawString(font, "STR " + strength, 65, 21, 0xF28C28, false);
        graphics.drawString(font, "SPD " + speed, 65, 39, 0x35D6E8, false);
        graphics.drawString(font, "DUR " + durability, 65, 57, 0x5B9BF0, false);
    }
}
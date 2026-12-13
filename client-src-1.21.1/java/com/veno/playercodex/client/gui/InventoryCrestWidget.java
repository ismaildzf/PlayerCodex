package com.veno.playercodex.client.gui;

import com.veno.playercodex.client.mixin.AbstractContainerScreenAccessor;
import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.config.VitalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;

/**
 * PlayerEX-style Vanilla Inventory top tabs (MC 1.21.1) using custom Minecraft pixel-art tab icons.
 */
public final class InventoryCrestWidget extends AbstractButton {
    public static final int TAB_WIDTH = 28;
    public static final int TAB_HEIGHT = 28;

    private final AbstractContainerScreen<?> parentScreen;
    private final boolean creativeMode;

    public InventoryCrestWidget(AbstractContainerScreen<?> parentScreen) {
        super(0, 0,
                parentScreen instanceof CreativeModeInventoryScreen ? 26 : TAB_WIDTH,
                parentScreen instanceof CreativeModeInventoryScreen ? 26 : TAB_HEIGHT,
                Component.translatable("gui.playercodex.title"));
        this.parentScreen = parentScreen;
        this.creativeMode = parentScreen instanceof CreativeModeInventoryScreen;
        syncPosition();
        this.setTooltip(Tooltip.create(Component.translatable("gui.playercodex.title")));
    }

    public void syncPosition() {
        if (parentScreen instanceof AbstractContainerScreenAccessor accessor) {
            VitalConfig.ClientUi ui = VitalConfig.get().clientUi;
            if (creativeMode) {
                this.setX(Math.max(2, accessor.playercodex$getLeftPos() - 26 + ui.inventoryButtonOffsetX));
                this.setY(Math.max(4, accessor.playercodex$getTopPos() + 8 + ui.inventoryButtonOffsetY));
            } else {
                this.setX(accessor.playercodex$getLeftPos() + 33 + ui.inventoryButtonOffsetX);
                this.setY(Math.max(2, accessor.playercodex$getTopPos() - 26 + ui.inventoryButtonOffsetY));
            }
        }
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        syncPosition();

        int points = ClientVitalCache.data().unspentPoints();
        boolean canLevel = ClientVitalCache.data().rpgLevel() < ClientVitalCache.maxRpgLevel()
                && ClientVitalCache.currentXpPoints() >= ClientVitalCache.nextLevelCost();
        boolean showDot = points > 0 || canLevel;

        if (creativeMode) {
            VanillaGuiRenderer.drawLeftSideTab(
                    g, getX(), getY(), getWidth(), getHeight(),
                    isHoveredOrFocused(), VanillaGuiRenderer.ICON_TAB_STATS, showDot
            );
            return;
        }

        if (parentScreen instanceof AbstractContainerScreenAccessor accessor) {
            VitalConfig.ClientUi ui = VitalConfig.get().clientUi;
            int invTabX = accessor.playercodex$getLeftPos() + 4 + ui.inventoryButtonOffsetX;
            int tabY = Math.max(2, accessor.playercodex$getTopPos() - 26 + ui.inventoryButtonOffsetY);
            VanillaGuiRenderer.drawTopTab(
                    g, invTabX, tabY, TAB_WIDTH, TAB_HEIGHT,
                    true, false, VanillaGuiRenderer.ICON_TAB_INVENTORY, false
            );
        }

        VanillaGuiRenderer.drawTopTab(
                g, getX(), getY(), TAB_WIDTH, TAB_HEIGHT,
                false, isHoveredOrFocused(), VanillaGuiRenderer.ICON_TAB_STATS, showDot
        );
    }

    @Override
    public void onPress() {
        Minecraft.getInstance().setScreen(new VitalCodexScreen(parentScreen));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}

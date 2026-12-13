package com.veno.playercodex.client.gui;

import com.veno.playercodex.client.platform.VitalClientServices;
import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.model.StatMilestone;
import com.veno.playercodex.core.title.DynamicTitleResolver;
import com.veno.playercodex.data.StatRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Authentic Minecraft Vanilla / PlayerEX-Style RPG Attributes Screen (MC 1.21.1).
 * Features a Book Inventory tab icon, custom 16x16 Minecraft HUD stat icons, dedicated Level-Up icon button,
 * crisp inline descriptions under every stat with live [+]/[-] previews, and a built-in milestone footer strip.
 */
public final class VitalCodexScreen extends Screen {
    private static final int PANEL_WIDTH = 296;
    private static final int PANEL_HEIGHT = 212;
    private static final int LEFT_COL_X = 8;
    private static final int LEFT_COL_W = 86;
    private static final int RIGHT_COL_X = 100;
    private static final int RIGHT_COL_W = 188;
    private static final int WELL_Y = 18;
    private static final int WELL_H = 170;
    private static final int ROW_H = 32;
    private static final int ROW_GAP = 1;
    private static final int FOOTER_Y = 191;
    private static final int FOOTER_H = 14;
    private static final int TAB_W = 28;
    private static final int TAB_H = 28;

    private final Screen parent;
    private int leftPos;
    private int topPos;
    private double scrollOffset = 0.0d;
    private Component tabTooltip = null;
    private StatDefinition hoveredStat = null;

    public VitalCodexScreen(Screen parent) {
        super(Component.translatable("gui.playercodex.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;
        ClientVitalCache.ensureClientStatsLoaded();
        VitalClientServices.network().requestSync();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(g);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.tabTooltip = null;
        this.hoveredStat = null;
        super.render(g, mouseX, mouseY, partialTick);

        PlayerVitalData data = ClientVitalCache.data();
        long currentXp = ClientVitalCache.currentXpPoints();
        long nextCost = ClientVitalCache.nextLevelCost();
        int maxLevel = ClientVitalCache.maxRpgLevel();

        int tabY = Math.max(2, topPos - 26);
        int invTabX = leftPos + 4;
        int vitalTabX = leftPos + 33;
        boolean hoverInvTab = isInside(mouseX, mouseY, invTabX, tabY, TAB_W, TAB_H);
        boolean hoverVitalTab = isInside(mouseX, mouseY, vitalTabX, tabY, TAB_W, TAB_H);

        // Inactive Inventory tab behind panel
        VanillaGuiRenderer.drawTopTab(g, invTabX, tabY, TAB_W, TAB_H, false, hoverInvTab, VanillaGuiRenderer.ICON_TAB_INVENTORY, false);

        // Authentic #C6C6C6 Minecraft container window
        VanillaGuiRenderer.drawVanillaPanel(g, leftPos, topPos, PANEL_WIDTH, PANEL_HEIGHT);

        // Active PlayerCodex Book tab seamlessly fused into top border
        VanillaGuiRenderer.drawTopTab(g, vitalTabX, tabY, TAB_W, TAB_H, true, hoverVitalTab, VanillaGuiRenderer.ICON_TAB_STATS, false);

        if (hoverInvTab) {
            this.tabTooltip = Component.translatable("gui.playercodex.tab.inventory");
        } else if (hoverVitalTab) {
            this.tabTooltip = Component.translatable("gui.playercodex.title");
        }

        renderLeftHeroPanel(g, data, currentXp, nextCost, maxLevel, mouseX, mouseY);
        renderRightAttributesPanel(g, data, mouseX, mouseY);

        if (this.tabTooltip != null) {
            g.renderTooltip(this.font, this.tabTooltip, mouseX, mouseY);
        }
    }

    private void renderLeftHeroPanel(
            GuiGraphics g,
            PlayerVitalData data,
            long currentXp,
            long nextCost,
            int maxLevel,
            int mouseX,
            int mouseY
    ) {
        int px = leftPos + LEFT_COL_X;
        int py = topPos + 7;

        g.drawString(this.font, Component.translatable("gui.playercodex.title"), px, py, VanillaGuiRenderer.TEXT_DARK, false);

        // Sunken black 3D player model box
        int boxX = px + 9;
        int boxY = topPos + 18;
        int boxW = 68;
        int boxH = 78;
        VanillaGuiRenderer.drawEntityBox(g, boxX, boxY, boxW, boxH);

        if (this.minecraft != null && this.minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g,
                    boxX + 2,
                    boxY + 2,
                    boxX + boxW - 2,
                    boxY + boxH - 2,
                    30,
                    0.0625f,
                    (float) mouseX,
                    (float) mouseY,
                    this.minecraft.player
            );
        }

        // Dynamic Title & RPG Level
        String titleKey = DynamicTitleResolver.resolveTitleKey(data);
        drawFittedCentered(g, Component.translatable(titleKey), px + LEFT_COL_W / 2, topPos + 100, LEFT_COL_W, VanillaGuiRenderer.TEXT_DARK);
        drawFittedCentered(g, Component.translatable("gui.playercodex.level_badge", data.rpgLevel(), maxLevel),
                px + LEFT_COL_W / 2, topPos + 111, LEFT_COL_W, VanillaGuiRenderer.TEXT_SUB);

        // Sunken Points & Refunds readout well
        int infoY = topPos + 124;
        VanillaGuiRenderer.drawSunkenWell(g, px, infoY, LEFT_COL_W, 26);
        int ptsColor = data.unspentPoints() > 0 ? VanillaGuiRenderer.TEXT_GREEN : VanillaGuiRenderer.TEXT_DARK;
        drawFittedCentered(g, Component.translatable("gui.playercodex.points_label", data.unspentPoints()),
                px + LEFT_COL_W / 2, infoY + 4, LEFT_COL_W - 6, ptsColor);
        drawFittedCentered(g, Component.translatable("gui.playercodex.refunds_label", data.refundPoints()),
                px + LEFT_COL_W / 2, infoY + 14, LEFT_COL_W - 6, VanillaGuiRenderer.TEXT_DARK);

        // XP Progress Caption + Vanilla Green XP Bar
        boolean isMax = data.rpgLevel() >= maxLevel;
        float ratio = isMax ? 1.0f : (nextCost > 0 ? Mth.clamp((float) currentXp / (float) nextCost, 0.0f, 1.0f) : 1.0f);
        boolean canLevelUp = !isMax && currentXp >= nextCost;

        String xpText = isMax ? "MAX" : formatCompact(currentXp) + " / " + formatCompact(nextCost) + " XP";
        drawFittedCentered(g, Component.literal(xpText), px + LEFT_COL_W / 2, topPos + 157, LEFT_COL_W,
                canLevelUp ? VanillaGuiRenderer.TEXT_GREEN : VanillaGuiRenderer.TEXT_DARK);
        VanillaGuiRenderer.drawVanillaXpBar(g, px, topPos + 168, LEFT_COL_W, 7, ratio);

        // Dedicated Level-Up Button with custom 16x16 XP Up-Arrow icon
        int btnY = topPos + 180;
        int btnH = 21;
        boolean hoverBtn = isInside(mouseX, mouseY, px, btnY, LEFT_COL_W, btnH);
        VanillaGuiRenderer.drawVanillaButton(g, px, btnY, LEFT_COL_W, btnH, canLevelUp, hoverBtn);

        if (!isMax) {
            VanillaGuiRenderer.drawIcon16(g, VanillaGuiRenderer.ICON_LEVEL_UP, px + 4, btnY + 2);
            int labelCenterX = px + 21 + (LEFT_COL_W - 23) / 2;
            int labelColor = canLevelUp ? (hoverBtn ? 0xFF80FF20 : 0xFFFFFFFF) : 0xFFA0A0A0;
            drawFittedCenteredShadow(g, Component.translatable("gui.playercodex.button.level_up"),
                    labelCenterX, btnY + 6, LEFT_COL_W - 25, labelColor);
        } else {
            drawFittedCenteredShadow(g, Component.translatable("gui.playercodex.button.max_level"),
                    px + LEFT_COL_W / 2, btnY + 6, LEFT_COL_W - 8, 0xFFA0A0A0);
        }
    }

    private void renderRightAttributesPanel(GuiGraphics g, PlayerVitalData data, int mouseX, int mouseY) {
        int areaX = leftPos + RIGHT_COL_X;
        int wellY = topPos + WELL_Y;

        g.drawString(this.font, Component.translatable("gui.playercodex.attributes_header"),
                areaX, topPos + 7, VanillaGuiRenderer.TEXT_DARK, false);

        // Sunken recessed well holding the stat rows
        VanillaGuiRenderer.drawSunkenWell(g, areaX, wellY, RIGHT_COL_W, WELL_H);

        int innerX = areaX + 3;
        int innerY = wellY + 3;
        int innerW = RIGHT_COL_W - 6;
        int innerH = WELL_H - 6;

        List<StatDefinition> stats = new ArrayList<>(StatRegistry.all());
        int totalContentH = stats.isEmpty() ? 0 : stats.size() * (ROW_H + ROW_GAP) - ROW_GAP;
        int maxScroll = Math.max(0, totalContentH - innerH);
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0.0d, maxScroll);

        int rowW = innerW - (maxScroll > 0 ? 5 : 0);

        g.enableScissor(innerX, innerY, innerX + innerW, innerY + innerH);

        for (int i = 0; i < stats.size(); i++) {
            StatDefinition stat = stats.get(i);
            int rowY = innerY + i * (ROW_H + ROW_GAP) - (int) Math.round(this.scrollOffset);
            if (rowY + ROW_H < innerY || rowY > innerY + innerH) {
                continue;
            }
            renderStatRow(g, stat, data, innerX, rowY, rowW, ROW_H, mouseX, mouseY, innerY, innerY + innerH);
        }

        g.disableScissor();

        if (maxScroll > 0) {
            int trackX = innerX + innerW - 3;
            g.fill(trackX, innerY, trackX + 3, innerY + innerH, VanillaGuiRenderer.SLOT_DARK);
            int thumbH = Math.max(16, Math.round((float) innerH * ((float) innerH / (float) totalContentH)));
            int thumbY = innerY + Math.round((float) (innerH - thumbH) * (float) (this.scrollOffset / maxScroll));
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, VanillaGuiRenderer.PANEL_BG);
        }

        // Clean built-in recessed Milestone Perk footer strip (zero floating item popups!)
        int footerY = topPos + FOOTER_Y;
        VanillaGuiRenderer.drawSunkenWell(g, areaX, footerY, RIGHT_COL_W, FOOTER_H);
        Component footerMsg = buildFooterMessage(data);
        int footerColor = this.hoveredStat != null ? VanillaGuiRenderer.TEXT_DARK : VanillaGuiRenderer.TEXT_SUB;
        drawFittedCentered(g, footerMsg, areaX + RIGHT_COL_W / 2, footerY + 3, RIGHT_COL_W - 8, footerColor);
    }

    private Component buildFooterMessage(PlayerVitalData data) {
        if (this.hoveredStat == null) {
            return Component.translatable("gui.playercodex.footer.hint");
        }
        int currentLvl = data.statLevel(this.hoveredStat.id());
        for (StatMilestone m : this.hoveredStat.milestones()) {
            if (m.requiredLevel() > currentLvl) {
                return Component.translatable(
                        "gui.playercodex.footer.perk",
                        m.requiredLevel(),
                        Component.translatable(m.translationKey()),
                        m.requiredLevel() - currentLvl
                );
            }
        }
        return Component.translatable("gui.playercodex.footer.all_perks");
    }

    private void renderStatRow(
            GuiGraphics g,
            StatDefinition stat,
            PlayerVitalData data,
            int x,
            int y,
            int w,
            int h,
            int mouseX,
            int mouseY,
            int clipTop,
            int clipBottom
    ) {
        int currentLvl = data.statLevel(stat.id());
        boolean inClip = mouseY >= clipTop && mouseY <= clipBottom;
        boolean hoverRow = inClip && isInside(mouseX, mouseY, x, y, w, h);
        if (hoverRow) {
            this.hoveredStat = stat;
        }

        VanillaGuiRenderer.drawStatRowCard(g, x, y, w, h, hoverRow);

        // Custom 16x16 Minecraft HUD pixel-art icon on card
        int iconX = x + 4;
        int iconY = y + 4;
        VanillaGuiRenderer.drawIcon16(g, VanillaGuiRenderer.iconForStat(stat.id()), iconX, iconY);

        // 3 minimal milestone dots (10 / 20 / 30) neatly beneath the icon
        int pipCount = Math.min(3, stat.milestones().size());
        if (pipCount > 0) {
            int pipStartX = iconX + 2;
            int pipY = y + 24;
            for (int mIdx = 0; mIdx < pipCount; mIdx++) {
                StatMilestone m = stat.milestones().get(mIdx);
                boolean unlocked = currentLvl >= m.requiredLevel();
                int px = pipStartX + mIdx * 5;
                g.fill(px, pipY, px + 3, pipY + 3, unlocked ? VanillaGuiRenderer.TEXT_GREEN : 0xFF8B8B8B);
            }
        }

        // Clean 14x14 Minecraft stone [-] and [+] buttons
        int btnSize = 14;
        int plusX = x + w - btnSize - 3;
        int minusX = plusX - btnSize - 2;
        int btnY = y + 3;

        boolean canAllocate = data.unspentPoints() > 0 && currentLvl < stat.maxLevel();
        boolean canRefund = data.refundPoints() > 0 && currentLvl > 0;
        boolean hoverPlus = inClip && isInside(mouseX, mouseY, plusX, btnY, btnSize, btnSize);
        boolean hoverMinus = inClip && isInside(mouseX, mouseY, minusX, btnY, btnSize, btnSize);

        VanillaGuiRenderer.drawVanillaButton(g, minusX, btnY, btnSize, btnSize, canRefund, hoverMinus);
        g.drawCenteredString(this.font, "-", minusX + 7, btnY + 3, canRefund ? (hoverMinus ? 0xFFFFFFA0 : 0xFFFFFFFF) : 0xFFA0A0A0);

        VanillaGuiRenderer.drawVanillaButton(g, plusX, btnY, btnSize, btnSize, canAllocate, hoverPlus);
        g.drawCenteredString(this.font, "+", plusX + 7, btnY + 3, canAllocate ? (hoverPlus ? 0xFF80FF20 : 0xFFFFFFFF) : 0xFFA0A0A0);

        // Top line: Stat Name (left) + Level Value (right, before buttons)
        int textX = x + 24;
        String lvlText = currentLvl + "/" + stat.maxLevel();
        int lvlW = this.font.width(lvlText);
        int lvlX = minusX - lvlW - 4;
        int nameMaxW = Math.max(28, lvlX - textX - 3);

        drawFittedLeft(g, Component.translatable(stat.translationKey()), textX, y + 5, nameMaxW, VanillaGuiRenderer.TEXT_DARK);
        g.drawString(this.font, lvlText, lvlX, y + 5,
                currentLvl > 0 ? VanillaGuiRenderer.TEXT_GREEN : VanillaGuiRenderer.TEXT_SUB, false);

        // Subtle inner hairline separating stat header from clean inline description below
        g.fill(textX, y + 17, x + w - 4, y + 18, VanillaGuiRenderer.ROW_INNER_DIVIDER);

        // Bottom line: Direct simple inline description right underneath the stat
        // Hovering [+] previews next value in dark green; hovering [-] previews refund in amber
        int deltaPreview = 0;
        if (hoverPlus && currentLvl < stat.maxLevel()) {
            deltaPreview = 1;
        } else if (hoverMinus && currentLvl > 0) {
            deltaPreview = -1;
        }
        Component desc = VanillaGuiRenderer.buildInlineDescription(stat, currentLvl, deltaPreview);
        int descMaxW = w - 28;
        int descColor = deltaPreview > 0
                ? VanillaGuiRenderer.TEXT_GREEN
                : (deltaPreview < 0 ? VanillaGuiRenderer.TEXT_AMBER : VanillaGuiRenderer.TEXT_SUB);
        drawFittedLeft(g, desc, textX, y + 20, descMaxW, descColor);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        // Top Inventory Tab -> switch back to Vanilla Inventory
        int tabY = Math.max(2, topPos - 26);
        if (isInside(mouseX, mouseY, leftPos + 4, tabY, TAB_W, TAB_H)) {
            playClick();
            if (this.parent != null) {
                this.minecraft.setScreen(this.parent);
            } else if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
            }
            return true;
        }

        // Level-Up button
        int px = leftPos + LEFT_COL_X;
        int btnY = topPos + 180;
        if (isInside(mouseX, mouseY, px, btnY, LEFT_COL_W, 21)) {
            PlayerVitalData data = ClientVitalCache.data();
            if (data.rpgLevel() < ClientVitalCache.maxRpgLevel()
                    && ClientVitalCache.currentXpPoints() >= ClientVitalCache.nextLevelCost()) {
                playClick();
                VitalClientServices.network().sendLevelUp();
            }
            return true;
        }

        // Stat [+] and [-] buttons
        int innerX = leftPos + RIGHT_COL_X + 3;
        int innerY = topPos + WELL_Y + 3;
        int innerW = RIGHT_COL_W - 6;
        int innerH = WELL_H - 6;

        if (isInside(mouseX, mouseY, innerX, innerY, innerW, innerH)) {
            List<StatDefinition> stats = new ArrayList<>(StatRegistry.all());
            int totalContentH = stats.isEmpty() ? 0 : stats.size() * (ROW_H + ROW_GAP) - ROW_GAP;
            int maxScroll = Math.max(0, totalContentH - innerH);
            int rowW = innerW - (maxScroll > 0 ? 5 : 0);
            PlayerVitalData data = ClientVitalCache.data();

            for (int i = 0; i < stats.size(); i++) {
                StatDefinition stat = stats.get(i);
                int rowY = innerY + i * (ROW_H + ROW_GAP) - (int) Math.round(this.scrollOffset);
                int btnSize = 14;
                int plusX = innerX + rowW - btnSize - 3;
                int minusX = plusX - btnSize - 2;
                int btnTop = rowY + 3;

                if (isInside(mouseX, mouseY, plusX, btnTop, btnSize, btnSize)) {
                    if (data.unspentPoints() > 0 && data.statLevel(stat.id()) < stat.maxLevel()) {
                        playClick();
                        VitalClientServices.network().sendAllocate(stat.id());
                    }
                    return true;
                }
                if (isInside(mouseX, mouseY, minusX, btnTop, btnSize, btnSize)) {
                    if (data.refundPoints() > 0 && data.statLevel(stat.id()) > 0) {
                        playClick();
                        VitalClientServices.network().sendRefund(stat.id());
                    }
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int innerX = leftPos + RIGHT_COL_X + 3;
        int innerY = topPos + WELL_Y + 3;
        int innerW = RIGHT_COL_W - 6;
        int innerH = WELL_H - 6;

        if (isInside(mouseX, mouseY, innerX, innerY, innerW, innerH)) {
            int totalContentH = Math.max(0, StatRegistry.size() * (ROW_H + ROW_GAP) - ROW_GAP);
            int maxScroll = Math.max(0, totalContentH - innerH);
            this.scrollOffset = Mth.clamp(this.scrollOffset - scrollY * 14.0d, 0.0d, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void drawFittedCentered(GuiGraphics g, Component text, int centerX, int y, int maxWidth, int color) {
        FormattedCharSequence seq = text.getVisualOrderText();
        int width = this.font.width(seq);
        if (width <= maxWidth || width <= 0) {
            g.drawString(this.font, seq, centerX - width / 2, y, color, false);
            return;
        }
        float scale = Math.max(0.72f, (float) maxWidth / (float) width);
        g.pose().pushPose();
        g.pose().translate(centerX, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        g.drawString(this.font, seq, -width / 2, 0, color, false);
        g.pose().popPose();
    }

    private void drawFittedCenteredShadow(GuiGraphics g, Component text, int centerX, int y, int maxWidth, int color) {
        FormattedCharSequence seq = text.getVisualOrderText();
        int width = this.font.width(seq);
        if (width <= maxWidth || width <= 0) {
            g.drawCenteredString(this.font, seq, centerX, y, color);
            return;
        }
        float scale = Math.max(0.72f, (float) maxWidth / (float) width);
        g.pose().pushPose();
        g.pose().translate(centerX, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        g.drawCenteredString(this.font, seq, 0, 0, color);
        g.pose().popPose();
    }

    private void drawFittedLeft(GuiGraphics g, Component text, int x, int y, int maxWidth, int color) {
        FormattedCharSequence seq = text.getVisualOrderText();
        int width = this.font.width(seq);
        if (width <= maxWidth || width <= 0) {
            g.drawString(this.font, seq, x, y, color, false);
            return;
        }
        float scale = Math.max(0.72f, (float) maxWidth / (float) width);
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        g.drawString(this.font, seq, 0, 0, color, false);
        g.pose().popPose();
    }

    private void playClick() {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static String formatCompact(long value) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(value);
    }
}

package com.veno.playercodex.client.gui;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.model.AttributeBinding;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.perk.VitalPerkCalculator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Shared Minecraft Vanilla / PlayerEX-style UI primitives (MC 1.21.1).
 * Uses custom 16x16 Minecraft-HUD-style PNG icons (never vanilla item stacks) and authentic #C6C6C6 container chrome.
 */
public final class VanillaGuiRenderer {
    public static final int PANEL_BG = 0xFFC6C6C6;
    public static final int PANEL_LIGHT = 0xFFFFFFFF;
    public static final int PANEL_SHADOW = 0xFF555555;
    public static final int PANEL_OUTLINE = 0xFF000000;

    public static final int WELL_BG = 0xFFA4A4A4;
    public static final int WELL_DARK = 0xFF555555;
    public static final int WELL_LIGHT = 0xFFFFFFFF;

    public static final int ROW_BG = 0xFFC6C6C6;
    public static final int ROW_HOVER_BG = 0xFFD2D2D2;
    public static final int ROW_LIGHT = 0xFFE6E6E6;
    public static final int ROW_SHADOW = 0xFF8B8B8B;

    public static final int TAB_INACTIVE_BG = 0xFFA4A4A4;
    public static final int TAB_INACTIVE_HOVER_BG = 0xFFB8B8B8;
    public static final int TAB_INACTIVE_LIGHT = 0xFFD9D9D9;
    public static final int TAB_INACTIVE_SHADOW = 0xFF555555;

    public static final int SLOT_DARK = 0xFF373737;
    public static final int SLOT_LIGHT = 0xFFFFFFFF;

    public static final int TEXT_DARK = 0xFF2E2E2E;
    public static final int TEXT_SUB = 0xFF4A4A4A;
    public static final int TEXT_GREEN = 0xFF156E2A;
    public static final int TEXT_AMBER = 0xFF8C4A0A;
    public static final int ROW_INNER_DIVIDER = 0xFFB0B0B0;

    public static final int XP_TRACK_BG = 0xFF1D3018;
    public static final int XP_FILL = 0xFF80FF20;
    public static final int XP_FILL_DARK = 0xFF5AC214;

    private static final ResourceLocation BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation BUTTON_DISABLED = ResourceLocation.withDefaultNamespace("widget/button_disabled");

    public static final ResourceLocation ICON_CONSTITUTION = PlayerCodexConstants.id("textures/gui/icons/constitution.png");
    public static final ResourceLocation ICON_STRENGTH = PlayerCodexConstants.id("textures/gui/icons/strength.png");
    public static final ResourceLocation ICON_DEXTERITY = PlayerCodexConstants.id("textures/gui/icons/dexterity.png");
    public static final ResourceLocation ICON_INTELLIGENCE = PlayerCodexConstants.id("textures/gui/icons/intelligence.png");
    public static final ResourceLocation ICON_LUCK = PlayerCodexConstants.id("textures/gui/icons/luck.png");
    public static final ResourceLocation ICON_LEVEL_UP = PlayerCodexConstants.id("textures/gui/icons/level_up.png");
    public static final ResourceLocation ICON_TAB_STATS = PlayerCodexConstants.id("textures/gui/icons/tab_stats.png");
    public static final ResourceLocation ICON_TAB_INVENTORY = PlayerCodexConstants.id("textures/gui/icons/tab_inventory.png");

    private static final DecimalFormat DEC_1 = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final DecimalFormat DEC_2 = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private VanillaGuiRenderer() {}

    public static ResourceLocation iconForStat(String statId) {
        if (statId == null) {
            return ICON_TAB_STATS;
        }
        return switch (statId) {
            case "constitution" -> ICON_CONSTITUTION;
            case "strength" -> ICON_STRENGTH;
            case "dexterity" -> ICON_DEXTERITY;
            case "intelligence" -> ICON_INTELLIGENCE;
            case "luck" -> ICON_LUCK;
            default -> ICON_TAB_STATS;
        };
    }

    public static void drawIcon16(GuiGraphics g, ResourceLocation texture, int x, int y) {
        g.blit(texture, x, y, 0.0f, 0.0f, 16, 16, 16, 16);
    }

    /**
     * Builds a clean, simple inline description directly shown underneath each stat value.
     * deltaPreview: +1 previews next upgrade, -1 previews refund, 0 shows current active or per-point summary.
     */
    public static Component buildInlineDescription(StatDefinition stat, int level, int deltaPreview) {
        int displayLevel = Math.max(0, Math.min(stat.maxLevel(), level + deltaPreview));
        if (displayLevel <= 0 && deltaPreview == 0) {
            return Component.translatable("stat.playercodex." + stat.id() + ".inline");
        }
        Component base = displayLevel <= 0
                ? Component.translatable("stat.playercodex." + stat.id() + ".inline")
                : formatActiveBonus(stat, displayLevel);
        if (deltaPreview > 0) {
            return Component.translatable("gui.playercodex.next_preview", base);
        }
        if (deltaPreview < 0) {
            return Component.translatable("gui.playercodex.refund_preview", base);
        }
        return base;
    }

    private static double bindingPerPoint(StatDefinition stat, String attributeToken, double fallback) {
        for (AttributeBinding binding : stat.bindings()) {
            if (binding.attributeId().contains(attributeToken)) {
                return binding.perPoint();
            }
        }
        return fallback;
    }

    private static Component formatActiveBonus(StatDefinition stat, int displayLevel) {
        return switch (stat.id()) {
            case "constitution" -> {
                double heartsPerPt = bindingPerPoint(stat, "max_health", 1.0d) / 2.0d;
                double kbPctPerPt = bindingPerPoint(stat, "knockback_resistance", 0.01d) * 100.0d;
                yield Component.translatable(
                        "stat.playercodex.constitution.active",
                        DEC_1.format(displayLevel * heartsPerPt),
                        DEC_1.format(displayLevel * kbPctPerPt)
                );
            }
            case "strength" -> {
                double dmgPerPt = bindingPerPoint(stat, "attack_damage", 0.25d);
                yield Component.translatable(
                        "stat.playercodex.strength.active",
                        DEC_2.format(displayLevel * dmgPerPt),
                        DEC_1.format(VitalPerkCalculator.critDamageBonusPercent(displayLevel))
                );
            }
            case "dexterity" -> {
                double atkSpdPctPerPt = bindingPerPoint(stat, "attack_speed", 0.012d) * 100.0d;
                double movePctPerPt = bindingPerPoint(stat, "movement_speed", 0.005d) * 100.0d;
                yield Component.translatable(
                        "stat.playercodex.dexterity.active",
                        DEC_1.format(displayLevel * atkSpdPctPerPt),
                        DEC_1.format(displayLevel * movePctPerPt),
                        DEC_1.format((VitalPerkCalculator.projectileDamageMultiplier(displayLevel) - 1.0f) * 100.0f)
                );
            }
            case "intelligence" -> Component.translatable(
                    "stat.playercodex.intelligence.active",
                    DEC_1.format((1.0f - VitalPerkCalculator.harmfulEffectDurationMultiplier(displayLevel)) * 100.0f),
                    VitalPerkCalculator.anvilXpRefundPercent(displayLevel)
            );
            case "luck" -> {
                double luckPerPt = bindingPerPoint(stat, "luck", 0.15d);
                yield Component.translatable(
                        "stat.playercodex.luck.active",
                        DEC_2.format(displayLevel * luckPerPt),
                        DEC_1.format(VitalPerkCalculator.rpgCritChance(displayLevel) * 100.0f)
                );
            }
            default -> Component.translatable(stat.descriptionKey());
        };
    }

    public static void drawVanillaPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y, x + w - 2, y + 1, PANEL_OUTLINE);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, PANEL_OUTLINE);
        g.fill(x, y + 2, x + 1, y + h - 2, PANEL_OUTLINE);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, PANEL_OUTLINE);
        g.fill(x + 1, y + 1, x + 2, y + 2, PANEL_OUTLINE);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, PANEL_OUTLINE);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, PANEL_OUTLINE);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, PANEL_OUTLINE);

        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, PANEL_BG);
        g.fill(x + 2, y + 1, x + w - 2, y + h - 1, PANEL_BG);

        g.fill(x + 2, y + 1, x + w - 3, y + 3, PANEL_LIGHT);
        g.fill(x + 1, y + 2, x + 3, y + h - 3, PANEL_LIGHT);

        g.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, PANEL_SHADOW);
        g.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, PANEL_SHADOW);

        g.fill(x + w - 3, y + 1, x + w - 2, y + 3, PANEL_BG);
        g.fill(x + 1, y + h - 3, x + 3, y + h - 2, PANEL_BG);
    }

    public static void drawSunkenWell(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w - 1, y + 1, WELL_DARK);
        g.fill(x, y, x + 1, y + h - 1, WELL_DARK);
        g.fill(x + 1, y + h - 1, x + w, y + h, WELL_LIGHT);
        g.fill(x + w - 1, y + 1, x + w, y + h, WELL_LIGHT);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, WELL_BG);
    }

    public static void drawStatRowCard(GuiGraphics g, int x, int y, int w, int h, boolean hovered) {
        int bg = hovered ? ROW_HOVER_BG : ROW_BG;
        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + w - 1, y + 1, ROW_LIGHT);
        g.fill(x, y, x + 1, y + h - 1, ROW_LIGHT);
        g.fill(x, y + h - 1, x + w, y + h, ROW_SHADOW);
        g.fill(x + w - 1, y, x + w, y + h, ROW_SHADOW);
    }

    public static void drawEntityBox(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w - 1, y + 1, SLOT_DARK);
        g.fill(x, y, x + 1, y + h - 1, SLOT_DARK);
        g.fill(x + 1, y + h - 1, x + w, y + h, SLOT_LIGHT);
        g.fill(x + w - 1, y + 1, x + w, y + h, SLOT_LIGHT);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000);
    }

    public static void drawVanillaButton(GuiGraphics g, int x, int y, int w, int h, boolean enabled, boolean hovered) {
        ResourceLocation sprite = !enabled ? BUTTON_DISABLED : (hovered ? BUTTON_HIGHLIGHTED : BUTTON_SPRITE);
        g.blitSprite(sprite, x, y, w, h);
    }

    public static void drawTopTab(GuiGraphics g, int x, int y, int w, int h, boolean active, boolean hovered, ResourceLocation icon, boolean showDot) {
        int topY = active ? y : y + 2;
        int tabH = active ? h + 3 : h - 2;
        int bg = active ? PANEL_BG : (hovered ? TAB_INACTIVE_HOVER_BG : TAB_INACTIVE_BG);
        int light = active ? PANEL_LIGHT : TAB_INACTIVE_LIGHT;
        int shadow = active ? PANEL_SHADOW : TAB_INACTIVE_SHADOW;

        g.fill(x + 2, topY, x + w - 2, topY + 1, PANEL_OUTLINE);
        g.fill(x + 1, topY + 1, x + 2, topY + 2, PANEL_OUTLINE);
        g.fill(x + w - 2, topY + 1, x + w - 1, topY + 2, PANEL_OUTLINE);
        g.fill(x, topY + 2, x + 1, topY + tabH, PANEL_OUTLINE);
        g.fill(x + w - 1, topY + 2, x + w, topY + tabH, PANEL_OUTLINE);

        g.fill(x + 1, topY + 2, x + w - 1, topY + tabH, bg);
        g.fill(x + 2, topY + 1, x + w - 2, topY + 3, bg);

        g.fill(x + 2, topY + 1, x + w - 3, topY + 3, light);
        g.fill(x + 1, topY + 2, x + 3, topY + tabH - (active ? 0 : 1), light);
        g.fill(x + w - 3, topY + 3, x + w - 1, topY + tabH - (active ? 2 : 0), shadow);

        if (active) {
            g.fill(x + 1, topY + tabH - 3, x + w - 1, topY + tabH + 1, PANEL_BG);
            g.fill(x + 1, topY + tabH - 3, x + 3, topY + tabH + 1, PANEL_LIGHT);
            g.fill(x + w - 3, topY + tabH - 3, x + w - 1, topY + tabH, PANEL_SHADOW);
        } else {
            g.fill(x + 1, topY + tabH - 1, x + w - 1, topY + tabH, PANEL_SHADOW);
        }

        int iconX = x + (w - 16) / 2;
        int iconY = topY + (active ? 6 : 5);
        drawIcon16(g, icon, iconX, iconY);

        if (showDot) {
            g.fill(x + w - 6, topY + 3, x + w - 1, topY + 8, 0xFF1A1A1A);
            g.fill(x + w - 5, topY + 4, x + w - 2, topY + 7, XP_FILL);
        }
    }

    public static void drawLeftSideTab(GuiGraphics g, int x, int y, int w, int h, boolean hovered, ResourceLocation icon, boolean showDot) {
        int bg = hovered ? PANEL_BG : TAB_INACTIVE_BG;
        int light = hovered ? PANEL_LIGHT : TAB_INACTIVE_LIGHT;

        g.fill(x + 2, y, x + w, y + 1, PANEL_OUTLINE);
        g.fill(x + 2, y + h - 1, x + w, y + h, PANEL_OUTLINE);
        g.fill(x, y + 2, x + 1, y + h - 2, PANEL_OUTLINE);
        g.fill(x + 1, y + 1, x + 2, y + 2, PANEL_OUTLINE);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, PANEL_OUTLINE);

        g.fill(x + 1, y + 2, x + w, y + h - 2, bg);
        g.fill(x + 2, y + 1, x + w, y + h - 1, bg);
        g.fill(x + 2, y + 1, x + w, y + 3, light);
        g.fill(x + 1, y + 2, x + 3, y + h - 3, light);
        g.fill(x + 2, y + h - 3, x + w, y + h - 1, PANEL_SHADOW);

        drawIcon16(g, icon, x + (w - 16) / 2 + 1, y + (h - 16) / 2);

        if (showDot) {
            g.fill(x + 3, y + 3, x + 8, y + 8, 0xFF1A1A1A);
            g.fill(x + 4, y + 4, x + 7, y + 7, XP_FILL);
        }
    }

    public static void drawVanillaXpBar(GuiGraphics g, int x, int y, int w, int h, float ratio) {
        g.fill(x, y, x + w, y + h, PANEL_OUTLINE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, XP_TRACK_BG);
        int fillW = Math.round((w - 2) * Math.max(0.0f, Math.min(1.0f, ratio)));
        if (fillW > 0) {
            g.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, XP_FILL);
            if (h >= 5) {
                g.fill(x + 1, y + h - 2, x + 1 + fillW, y + h - 1, XP_FILL_DARK);
            }
        }
    }
}

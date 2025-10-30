package com.tomw.storagesense.hud;

import com.tomw.storagesense.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class HudOverlay {
    private static volatile boolean inventoryFullFlag = false;
    private static volatile String chestStatusText = null; // null when not looking at a chest

    public static void setInventoryFull(boolean full) {
        inventoryFullFlag = full;
    }

    public static void setChestStatus(String textOrNull) {
        chestStatusText = textOrNull;
    }

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickDelta) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;

        int screenWidth = mc.getWindow().getScaledWidth();

        if (ModConfig.get().showInventoryFullAlert && inventoryFullFlag) {
            String text = "Inventory Full!";
            int width = tr.getWidth(text);
            context.drawTextWithShadow(tr, Text.literal(text), screenWidth - width - 4, 4, 0xFFFF5555);
        }

        if (ModConfig.get().showChestFullAlert && chestStatusText != null) {
            String[] lines = chestStatusText.split("\\n");
            int screenHeight = mc.getWindow().getScaledHeight();
            int y = (int)(screenHeight / 2f + 12);
            for (String line : lines) {
                int width = tr.getWidth(line);
                int x = (int)((screenWidth - width) / 2f);
                context.drawTextWithShadow(tr, Text.literal(line), x, y, 0xFFFFFFFF);
                y += 10; // line spacing
            }
        }
    }
}



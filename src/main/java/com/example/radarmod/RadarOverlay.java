package com.example.radarmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

public class RadarOverlay {

    private static final int RADAR_RADIUS = 50;
    private static final double SCAN_RANGE = 40.0;

    public static final IGuiOverlay HUD_RADAR = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.level == null || mc.options.hideGui) {
            return;
        }

        int centerX = screenWidth - RADAR_RADIUS - 15;
        int centerY = RADAR_RADIUS + 15;

        drawGreenCircularRadar(guiGraphics, centerX, centerY, RADAR_RADIUS);

        float yaw = player.getViewYRot(partialTick);
        double angleRad = Math.toRadians(-yaw);
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);

        AABB searchBox = player.getBoundingBox().inflate(SCAN_RANGE);
        List<Entity> entities = mc.level.getEntities(player, searchBox, e -> e instanceof LivingEntity && e.isAlive());

        for (Entity entity : entities) {
            double dx = entity.getX() - player.getX();
            double dz = entity.getZ() - player.getZ();

            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > SCAN_RANGE) continue;

            double rotatedX = dx * cos - dz * sin;
            double rotatedZ = dx * sin + dz * cos;

            int dotX = centerX - (int) ((rotatedX / SCAN_RANGE) * RADAR_RADIUS);
            int dotY = centerY - (int) ((rotatedZ / SCAN_RANGE) * RADAR_RADIUS);

            int color;
            if (entity instanceof Player otherPlayer) {
                color = 0xFF00FFFF;
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(dotX, dotY - 6, 0);
                guiGraphics.pose().scale(0.6f, 0.6f, 1.0f);
                guiGraphics.drawCenteredString(mc.font, otherPlayer.getName().getString(), 0, 0, color);
                guiGraphics.pose().popPose();
            } else if (entity instanceof Enemy) {
                color = 0xFFFF2222;
            } else {
                color = 0xFFFFEE00;
            }

            guiGraphics.fill(dotX - 1, dotY - 1, dotX + 2, dotY + 2, color);
        }

        guiGraphics.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFFFFFF);
        guiGraphics.fill(centerX - 1, centerY - 5, centerX + 1, centerY - 2, 0xFFFFFFFF);
    };

    private static void drawGreenCircularRadar(GuiGraphics guiGraphics, int cx, int cy, int radius) {
        int bgColor = 0x99062B0C;
        int borderColor = 0xFF22FF44;
        int ringColor = 0x5522FF44;

        int rSq = radius * radius;
        int innerBorderSq = (radius - 2) * (radius - 2);
        int midRingOuterSq = (radius / 2) * (radius / 2);
        int midRingInnerSq = (radius / 2 - 1) * (radius / 2 - 1);

        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                int distSq = x * x + y * y;
                if (distSq <= rSq) {
                    if (distSq >= innerBorderSq) {
                        guiGraphics.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, borderColor);
                    } else if (distSq <= midRingOuterSq && distSq >= midRingInnerSq) {
                        guiGraphics.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, ringColor);
                    } else {
                        guiGraphics.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, bgColor);
                    }
                }
            }
        }

        guiGraphics.fill(cx - radius + 2, cy, cx + radius - 2, cy + 1, ringColor);
        guiGraphics.fill(cx, cy - radius + 2, cx + 1, cy + radius - 2, ringColor);
    }
}

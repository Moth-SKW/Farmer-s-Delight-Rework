package moth.farmersdelightrework.farmersdelight.client;

import moth.farmersdelightrework.FarmersDelightRework;
import moth.farmersdelightrework.farmersdelight.FarmersDelightCompat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class FarmersDelightHeartHud {
    private static final Identifier VIGOR_FULL = texture("vigor_heart");
    private static final Identifier VIGOR_HALF = texture("vigor_heart_half");
    private static final Identifier VIGOR_HARDCORE_FULL = texture("vigor_heart_hardcore");
    private static final Identifier VIGOR_HARDCORE_HALF = texture("vigor_heart_hardcore_half");
    private static final Identifier VIGOR_FULL_FLASH = texture("vigor_heart_flash");
    private static final Identifier VIGOR_HALF_FLASH = texture("vigor_heart_half_flash");
    private static final Identifier VIGOR_HARDCORE_FULL_FLASH = texture("vigor_heart_hardcore_flash");
    private static final Identifier VIGOR_HARDCORE_HALF_FLASH = texture("vigor_heart_hardcore_half_flash");
    private static final Identifier HEARTY_FULL = texture("hearty_regen_overlay");
    private static final Identifier HEARTY_HALF = texture("hearty_regen_overlay_half");
    private static final int HEART_SIZE = 9;
    private static final int HEARTS_PER_ROW = 10;
    private static final int VIGOR_HEART_COLOR = 0xB3FFFFFF;
    private static final int HEARTY_FRAMES = 3;
    private static final int HEARTY_FPS = 7;
    private static final float HEARTY_MIN_HEALING_HEALTH = 13.0F;

    private FarmersDelightHeartHud() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null
                || !client.interactionManager.getCurrentGameMode().isSurvivalLike()) {
            return;
        }

        int maxHealth = MathHelper.ceil(player.getMaxHealth());
        if (maxHealth <= 0) return;

        int vigorPoints = player.hasStatusEffect(FarmersDelightCompat.VIGOR)
                ? MathHelper.ceil(FarmersDelightHudState.vigorHealth()) : 0;
        boolean heartyCanHeal = player.hasStatusEffect(FarmersDelightCompat.HEARTY)
                && player.getHealth() > HEARTY_MIN_HEALING_HEALTH && player.getHealth() < player.getMaxHealth();
        if (vigorPoints <= 0 && !heartyCanHeal) return;

        int left = context.getScaledWindowWidth() / 2 - 91;
        int top = context.getScaledWindowHeight() - 39;
        int healthRows = MathHelper.ceil((maxHealth + MathHelper.ceil(player.getAbsorptionAmount())) / 20.0F);
        int rowSpacing = Math.max(10 - (healthRows - 2), 3);
        boolean hardcore = client.world != null && client.world.getLevelProperties().isHardcore();
        int healthPoints = MathHelper.ceil(player.getHealth());
        int heartSlots = MathHelper.ceil(maxHealth / 2.0F);

        renderVigor(context, heartSlots, left, top, rowSpacing, vigorPoints, hardcore,
                FarmersDelightHudState.shouldFlashVigorHearts());
        if (heartyCanHeal) {
            renderHearty(context, heartSlots, left, top, rowSpacing, maxHealth, healthPoints, vigorPoints);
        }
    }

    private static void renderVigor(DrawContext context, int heartSlots, int left, int top, int rowSpacing,
                                    int vigorPoints, boolean hardcore, boolean flash) {
        for (int slot = 0; slot < heartSlots; slot++) {
            int slotStart = slot * 2;
            if (vigorPoints <= slotStart) continue;
            boolean full = vigorPoints >= slotStart + 2;
            int x = heartX(left, slot);
            int y = heartY(top, rowSpacing, slot) + VigorHeartWiggleTracker.offsetFor(slot);
            blitVigorHeart(context, vigorTexture(full, hardcore, flash), x, y);
        }
    }

    private static Identifier vigorTexture(boolean full, boolean hardcore, boolean flash) {
        if (full) return hardcore ? (flash ? VIGOR_HARDCORE_FULL_FLASH : VIGOR_HARDCORE_FULL)
                : (flash ? VIGOR_FULL_FLASH : VIGOR_FULL);
        return hardcore ? (flash ? VIGOR_HARDCORE_HALF_FLASH : VIGOR_HARDCORE_HALF)
                : (flash ? VIGOR_HALF_FLASH : VIGOR_HALF);
    }

    private static void renderHearty(DrawContext context, int heartSlots, int left, int top, int rowSpacing,
                                     int maxHealth, int healthPoints, int vigorPoints) {
        int frameY = heartyFrame() * HEART_SIZE;
        for (int slot = 0; slot < heartSlots; slot++) {
            int slotStart = slot * 2;
            if (slotStart >= maxHealth || healthPoints >= slotStart + 2 || vigorPoints > slotStart) continue;
            Identifier texture = healthPoints == slotStart + 1 ? HEARTY_HALF : HEARTY_FULL;
            context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, heartX(left, slot), heartY(top, rowSpacing, slot),
                    0.0F, frameY, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE * HEARTY_FRAMES);
        }
    }

    private static int heartyFrame() {
        return (int) ((System.currentTimeMillis() * HEARTY_FPS / 1000L) % HEARTY_FRAMES);
    }

    private static int heartX(int left, int slot) {
        return left + slot % HEARTS_PER_ROW * 8;
    }

    private static int heartY(int top, int rowSpacing, int slot) {
        return top - slot / HEARTS_PER_ROW * rowSpacing;
    }

    private static void blitHeart(DrawContext context, Identifier texture, int x, int y) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F,
                HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE);
    }

    private static void blitVigorHeart(DrawContext context, Identifier texture, int x, int y) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F,
                HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE, VIGOR_HEART_COLOR);
    }

    private static Identifier texture(String name) {
        return FarmersDelightRework.id("textures/gui/farmersdelight/" + name + ".png");
    }
}

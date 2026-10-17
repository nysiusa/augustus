package net.augustus.modules.render;

import java.awt.Color;
import java.lang.reflect.Field;

import net.augustus.events.EventRender2D;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.util.BlockPos;

/**
 * Break Progress – shows mining % near the crosshair.
 */
public class BreakProgress extends Module {

    public final BooleanValue shadow = new BooleanValue(1, "Shadow", this, true);
    public final ColorSetting textColor = new ColorSetting(2, "Color", this, new Color(255, 255, 255));

    private Field damageField;
    private Field blockField;
    private Field hittingField;
    private boolean fieldsReady = false;

    public BreakProgress() {
        super("BreakProgress", new Color(100, 200, 255), Categorys.RENDER);
        findFields();
    }

    private void findFields() {
        // Try PlayerControllerMP and any subclass (OptiFine etc.)
        Class<?>[] classes = new Class<?>[] {
            PlayerControllerMP.class,
            mc.playerController != null ? mc.playerController.getClass() : null
        };

        for (Class<?> c : classes) {
            if (c == null) continue;
            while (c != null && c != Object.class) {
                if (damageField == null) damageField = getField(c, "curBlockDamageMP");
                if (blockField == null) blockField = getField(c, "currentBlock");
                if (hittingField == null) hittingField = getField(c, "isHittingBlock");
                c = c.getSuperclass();
            }
        }
        fieldsReady = damageField != null && hittingField != null;
    }

    private Field getField(Class<?> c, String name) {
        try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Call from GuiIngameHook.renderGameOverlay
     */
    public void render() {
        if (!isToggled() || mc.thePlayer == null || mc.playerController == null) return;

        // re-scan once if playerController class changed
        if (!fieldsReady) {
            findFields();
            if (!fieldsReady) return;
        }

        try {
            boolean hitting = hittingField.getBoolean(mc.playerController);
            float dmg = damageField.getFloat(mc.playerController);

            // also treat any damage > 0 as breaking
            if (!hitting && dmg <= 0.01f) return;
            if (dmg <= 0.01f) return;

            int pct = Math.min(100, (int) Math.ceil(dmg * 100.0f));
            String text = pct + "%";

            ScaledResolution sr = new ScaledResolution(mc);
            // Always under crosshair – reliable in HUD pass
            float x = sr.getScaledWidth() / 2f;
            float y = sr.getScaledHeight() / 2f + 10f;

            int col = textColor.getColor().getRGB();
            float tw = mc.fontRendererObj.getStringWidth(text);

            if (shadow.getBoolean()) {
                mc.fontRendererObj.drawStringWithShadow(text, x - tw / 2f, y, col);
            } else {
                mc.fontRendererObj.drawString(text, x - tw / 2f, y, col, false);
            }
        } catch (Exception e) {
            // fields might be wrong type – force re-find next frame
            fieldsReady = false;
        }
    }

    @EventTarget
    public void onRender2D(EventRender2D e) {
        render();
    }
}

package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Mouse;

/**
 * KeyStrokes – WASD + mouse buttons + space (jump bar)
 * Style similar to classic dark keyboxes.
 */
public class KeyStrokes extends Module {

    public final DoubleValue xPos = new DoubleValue(1, "X", this, 5.0, 0.0, 500.0, 0);
    public final DoubleValue yPos = new DoubleValue(2, "Y", this, 120.0, 0.0, 500.0, 0);
    public final DoubleValue scale = new DoubleValue(3, "Scale", this, 1.0, 0.5, 2.0, 1);
    public final BooleanValue showMouse = new BooleanValue(4, "MouseButtons", this, true);
    public final BooleanValue showSpace = new BooleanValue(5, "JumpBar", this, true);
    public final ColorSetting bgColor = new ColorSetting(6, "Background", this, new Color(0, 0, 0, 140));
    public final ColorSetting pressedColor = new ColorSetting(7, "Pressed", this, new Color(255, 255, 255, 180));
    public final ColorSetting textColor = new ColorSetting(8, "Text", this, new Color(255, 255, 255));

    private final int keySize = 22;
    private final int gap = 3;

    public KeyStrokes() {
        super("KeyStrokes", new Color(180, 180, 180), Categorys.RENDER);
    }

    /**
     * Call from GuiIngameHook.renderGameOverlay:
     *   if (mm.keyStrokes.isToggled()) mm.keyStrokes.render();
     */
    public void render() {
        if (!isToggled() || mc.thePlayer == null) return;

        float s = (float) scale.getValue();
        float baseX = (float) xPos.getValue();
        float baseY = (float) yPos.getValue();

        GlStateManager.pushMatrix();
        GlStateManager.translate(baseX, baseY, 0);
        GlStateManager.scale(s, s, 1f);

        int ks = keySize;
        int g = gap;

        // W row (centered above ASD)
        drawKey(ks + g, 0, ks, ks, "W", mc.gameSettings.keyBindForward);

        // A S D row
        drawKey(0, ks + g, ks, ks, "A", mc.gameSettings.keyBindLeft);
        drawKey(ks + g, ks + g, ks, ks, "S", mc.gameSettings.keyBindBack);
        drawKey((ks + g) * 2, ks + g, ks, ks, "D", mc.gameSettings.keyBindRight);

        int rowY = (ks + g) * 2;

        // LMB RMB
        if (showMouse.getBoolean()) {
            int mw = (int) ((ks * 3 + g * 2 - g) / 2f);
            boolean lmb = Mouse.isButtonDown(0);
            boolean rmb = Mouse.isButtonDown(1);
            drawKeyBox(0, rowY, mw, ks, "LMB", lmb);
            drawKeyBox(mw + g, rowY, mw, ks, "RMB", rmb);
            rowY += ks + g;
        }

        // Space / Jump bar
        if (showSpace.getBoolean()) {
            int fullW = ks * 3 + g * 2;
            drawKeyBox(0, rowY, fullW, (int) (ks * 0.7f), "SPACE", mc.gameSettings.keyBindJump.isKeyDown());
        }

        GlStateManager.popMatrix();
    }

    private void drawKey(int x, int y, int w, int h, String label, KeyBinding bind) {
        drawKeyBox(x, y, w, h, label, bind.isKeyDown());
    }

    private void drawKeyBox(int x, int y, int w, int h, String label, boolean pressed) {
        int bg = pressed ? pressedColor.getColor().getRGB() : bgColor.getColor().getRGB();
        int fg = pressed ? new Color(0, 0, 0, 220).getRGB() : textColor.getColor().getRGB();

        // background
        Gui.drawRect(x, y, x + w, y + h, bg);

        // subtle border
        int border = new Color(255, 255, 255, pressed ? 40 : 25).getRGB();
        Gui.drawRect(x, y, x + w, y + 1, border);
        Gui.drawRect(x, y + h - 1, x + w, y + h, border);
        Gui.drawRect(x, y, x + 1, y + h, border);
        Gui.drawRect(x + w - 1, y, x + w, y + h, border);

        // label centered
        float tw = mc.fontRendererObj.getStringWidth(label);
        float tx = x + (w - tw) / 2f;
        float ty = y + (h - mc.fontRendererObj.FONT_HEIGHT) / 2f + 0.5f;
        mc.fontRendererObj.drawStringWithShadow(label, tx, ty, fg);
    }
}

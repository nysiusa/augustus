package net.augustus.utils.skid.xylitol;

import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.skid.tenacity.GLUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class RenderUtil implements MC {
    public static int deltaTime;
    static double frameDeltaTime = 0.0;
    private static final Tessellator tessellator = Tessellator.getInstance();
    private static final WorldRenderer worldrenderer;

    public RenderUtil() {
    }

    public static Color tripleColor(int rgbValue, float alpha) {
        alpha = Math.min(1.0F, Math.max(0.0F, alpha));
        return new Color(rgbValue, rgbValue, rgbValue, (int)(255.0F * alpha));
    }

    public static Color applyOpacity(Color color, float opacity) {
        opacity = Math.min(1.0F, Math.max(0.0F, opacity));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * opacity));
    }

    public static void drawRectWH1(double x, double y, double width, double height, int color) {
        resetColor();
        setAlphaLimit(0.0F);
        GLUtil.setup2DRendering(true);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos(x, y, 0.0).color(color).endVertex();
        worldrenderer.pos(x, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y, 0.0).color(color).endVertex();
        tessellator.draw();
        GLUtil.end2DRendering();
    }

    public static void resetColor() {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void setAlphaLimit(float limit) {
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, (float)((double)limit * 0.01));
    }

    public static void color(int color) {
        float f = (float)(color >> 24 & 255) / 255.0F;
        float f1 = (float)(color >> 16 & 255) / 255.0F;
        float f2 = (float)(color >> 8 & 255) / 255.0F;
        float f3 = (float)(color & 255) / 255.0F;
        GL11.glColor4f(f1, f2, f3, f);
    }

    public static double getFrameDeltaTime() {
        return frameDeltaTime;
    }

    public static void setFrameDeltaTime(double frameDeltaTime) {
        RenderUtil.frameDeltaTime = frameDeltaTime;
    }

    public static void drawBigHead(float x, float y, float width, float height, AbstractClientPlayer player) {
        double offset = (double)(-(player.hurtTime * 23));
        color((new Color(255, (int)(255.0 + offset), (int)(255.0 + offset))).getRGB());
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect(x, y, 8.0F, 8.0F, 8.0F, 8.0F, width, height, 64.0F, 64.0F);
        GlStateManager.disableBlend();
        GlStateManager.resetColor();
    }

    public static void drawRect(double left, double top, double right, double bottom, int color) {
        double j;
        if (left < right) {
            j = left;
            left = right;
            right = j;
        }

        if (top < bottom) {
            j = top;
            top = bottom;
            bottom = j;
        }

        resetColor();
        setAlphaLimit(0.0F);
        GLUtil.setup2DRendering(true);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos(left, bottom, 0.0).color(color).endVertex();
        worldrenderer.pos(right, bottom, 0.0).color(color).endVertex();
        worldrenderer.pos(right, top, 0.0).color(color).endVertex();
        worldrenderer.pos(left, top, 0.0).color(color).endVertex();
        tessellator.draw();
        GLUtil.end2DRendering();
    }

    public static void drawRectWH(double x, double y, double width, double height, int color) {
        resetColor();
        setAlphaLimit(0.0F);
        GLUtil.setup2DRendering(true);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos(x, y, 0.0).color(color).endVertex();
        worldrenderer.pos(x, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y, 0.0).color(color).endVertex();
        tessellator.draw();
        GLUtil.end2DRendering();
    }

    public static void scissorStart(double x, double y, double width, double height) {
        GL11.glEnable(3089);
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        double scale = (double)sr.getScaleFactor();
        double finalHeight = height * scale;
        double finalY = ((double)sr.getScaledHeight() - y) * scale;
        double finalX = x * scale;
        double finalWidth = width * scale;
        GL11.glScissor((int)finalX, (int)(finalY - finalHeight), (int)finalWidth, (int)finalHeight);
    }

    public static void scissorEnd() {
        GL11.glDisable(3089);
    }

    static {
        worldrenderer = tessellator.getWorldRenderer();
    }
}


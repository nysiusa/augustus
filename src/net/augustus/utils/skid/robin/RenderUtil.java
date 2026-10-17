package net.augustus.utils.skid.robin;

import java.awt.Color;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

public class RenderUtil implements MC {
    private static final Frustum FRUSTUM = new Frustum();

    public RenderUtil() {
    }

    public static void glColor(int color) {
        float f = (float)(color >> 24 & 255) / 255.0F;
        float f1 = (float)(color >> 16 & 255) / 255.0F;
        float f2 = (float)(color >> 8 & 255) / 255.0F;
        float f3 = (float)(color & 255) / 255.0F;
        GL11.glColor4f(f1, f2, f3, f);
    }

    public static void drawLoadingCircle(float x2, float y2) {
        for(int i = 0; i < 2; ++i) {
            int rot = (int)(System.nanoTime() / 5000000L * (long)i % 360L);
            drawCircle(x2, y2, (float)(i * 8), rot - 180, rot);
        }

    }

    public static void drawCircle(float x2, float y2, float radius, int start, int end) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        glColor(Color.WHITE.getRGB());
        GL11.glEnable(2848);
        GL11.glLineWidth(3.0F);
        GL11.glBegin(3);

        for(float i = (float)end; i >= (float)start; i -= 4.0F) {
            GL11.glVertex2f((float)((double)x2 + Math.cos((double)i * Math.PI / 180.0) * (double)(radius * 1.001F)), (float)((double)y2 + Math.sin((double)i * Math.PI / 180.0) * (double)(radius * 1.001F)));
        }

        GL11.glEnd();
        GL11.glDisable(2848);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRectBordered(double x2, double y2, double x1, double y1, double width, int internalColor, int borderColor) {
        rectangle(x2 + width, y2 + width, x1 - width, y1 - width, internalColor);
        rectangle(x2 + width, y2, x1 - width, y2 + width, borderColor);
        rectangle(x2, y2, x2 + width, y1, borderColor);
        rectangle(x1 - width, y2, x1, y1, borderColor);
        rectangle(x2 + width, y1 - width, x1 - width, y1, borderColor);
    }

    public static void rectangle(double left, double top, double right, double bottom, int color) {
        double var5;
        if (left < right) {
            var5 = left;
            left = right;
            right = var5;
        }

        if (top < bottom) {
            var5 = top;
            top = bottom;
            bottom = var5;
        }

        float var6 = (float)(color >> 24 & 255) / 255.0F;
        float var7 = (float)(color >> 16 & 255) / 255.0F;
        float var8 = (float)(color >> 8 & 255) / 255.0F;
        float var9 = (float)(color & 255) / 255.0F;
        WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(var7, var8, var9, var6);
        worldRenderer.begin(7, DefaultVertexFormats.POSITION);
        worldRenderer.pos(left, bottom, 0.0).endVertex();
        worldRenderer.pos(right, bottom, 0.0).endVertex();
        worldRenderer.pos(right, top, 0.0).endVertex();
        worldRenderer.pos(left, top, 0.0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawESPRect(float left, float top, float right, float bottom, int color) {
        float f3;
        if (left < right) {
            f3 = left;
            left = right;
            right = f3;
        }

        if (top < bottom) {
            f3 = top;
            top = bottom;
            bottom = f3;
        }

        f3 = (float)(color >> 24 & 255) / 255.0F;
        float f = (float)(color >> 16 & 255) / 255.0F;
        float f1 = (float)(color >> 8 & 255) / 255.0F;
        float f2 = (float)(color & 255) / 255.0F;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(f, f1, f2, f3);
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);
        worldrenderer.pos((double)left, (double)bottom, 0.0).endVertex();
        worldrenderer.pos((double)right, (double)bottom, 0.0).endVertex();
        worldrenderer.pos((double)right, (double)top, 0.0).endVertex();
        worldrenderer.pos((double)left, (double)top, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static boolean isInViewFrustrum(Entity entity) {
        return isInViewFrustrum(entity.getEntityBoundingBox()) || entity.ignoreFrustumCheck;
    }

    private static boolean isInViewFrustrum(AxisAlignedBB bb) {
        Entity current = mc.getRenderViewEntity();
        FRUSTUM.setPosition(current.posX, current.posY, current.posZ);
        return FRUSTUM.isBoundingBoxInFrustum(bb);
    }

    public static int darker(int color) {
        return darker(color, 0.6F);
    }

    public static Color reAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static int darker(int color, float factor) {
        int r2 = (int)((float)(color >> 16 & 255) * factor);
        int g2 = (int)((float)(color >> 8 & 255) * factor);
        int b2 = (int)((float)(color & 255) * factor);
        int a = color >> 24 & 255;
        return (r2 & 255) << 16 | (g2 & 255) << 8 | b2 & 255 | (a & 255) << 24;
    }
}

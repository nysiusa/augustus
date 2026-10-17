package net.augustus.utils;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.modules.render.ESP;
import net.augustus.utils.skid.idek.Esp2DUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Timer;
import org.lwjgl.opengl.GL11;

import static net.augustus.utils.interfaces.MC.mc;

public class CustomRenderUtil {
    public CustomRenderUtil() {
    }

    public void renderTracers(EntityLivingBase e, float red, float green, float blue, float alpha, float lineWidth, boolean isFeet) {
        lineWidth /= 2.0F;
        double dist = (double)(Math.min(Math.max(mc.thePlayer.getDistanceToEntity(e), 6.0F), 36.0F) - 6.0F);
        Color color = new Color(red, green, blue, alpha);
        float[] hsbColor = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null);
        int colorRGB = Color.HSBtoRGB((float)(0.01141552533954382 * dist), hsbColor[1], hsbColor[2]);
        float f = (float)(colorRGB >> 24 & 255) / 255.0F;
        red = (float)(colorRGB >> 16 & 255) / 255.0F;
        green = (float)(colorRGB >> 8 & 255) / 255.0F;
        blue = (float)(colorRGB & 255) / 255.0F;
        String feet;
        if (isFeet) {
            feet = "Feet";
        } else {
            feet = "CrossHair";
        }

        RenderUtil.drawTracers(e, red, green, blue, alpha, lineWidth, feet);
    }

    public void renderESP(EntityLivingBase entity, float red, float green, float blue, float alpha, float lineWidth, boolean teamColor, boolean otherColorWhenHit, boolean healthLine, boolean hase, boolean box, boolean fakeCorner, boolean fake2D, boolean other2D) {
        lineWidth /= 2.0F;
        int i = 16777215;
        if (teamColor && entity instanceof EntityPlayer) {
            ScorePlayerTeam scoreplayerteam = (ScorePlayerTeam)entity.getTeam();
            if (scoreplayerteam != null) {
                String s = FontRenderer.getFormatFromString(scoreplayerteam.getColorPrefix());
                if (s.length() >= 2) {
                    i = mc.fontRendererObj.getColorCode(s.charAt(1));
                }
            }

            red = (float)(i >> 16 & 255) / 255.0F;
            green = (float)(i >> 8 & 255) / 255.0F;
            blue = (float)(i & 255) / 255.0F;
        }

        if (entity.hurtTime > 0 && otherColorWhenHit) {
            red /= 255.0F;
            green /= 255.0F;
            blue /= 255.0F;
        }

        if (mc.thePlayer.getDistanceToEntity(entity) > 1.0F) {
            double d0 = (double)(1.0F - mc.thePlayer.getDistanceToEntity(entity) / 20.0F);
            if (d0 < 0.3) {
                d0 = 0.3;
            }

            lineWidth = (float)((double)lineWidth * d0);
        }

        Color other2dcolor = new Color(red, green, blue, alpha);
        if (healthLine) {
            float r = entity.getHealth() / entity.getMaxHealth();
            GL11.glPushMatrix();
            RenderManager renderManager = mc.getRenderManager();
            Timer timer = mc.timer;
            GL11.glTranslated(entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)timer.renderPartialTicks - renderManager.renderPosX, entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)timer.renderPartialTicks - renderManager.renderPosY - 0.2, entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)timer.renderPartialTicks - renderManager.renderPosZ);
            GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
            GL11.glScalef(0.03F, 0.03F, 0.03F);
            Gui.drawRect(21, -1, 26, 75, Color.black.getRGB());
            Gui.drawRect(22, (int)(74.0F * r), 25, 74, Color.darkGray.getRGB());
            Gui.drawRect(22, 0, 25, (int)(74.0F * r), ESP.getHealthColor(entity.getHealth(), entity.getMaxHealth()).getRGB());
            GL11.glBlendFunc(770, 771);
            GlStateManager.resetColor();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }

        double z;
        double x;
        double y;
        if (hase && !entity.isDead && entity != mc.thePlayer && Esp2DUtil.isInViewFrustrum(entity)) {
            x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
            y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY;
            z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
            GL11.glPushMatrix();
            GL11.glTranslated(x, y - 0.2, z);
            GlStateManager.disableDepth();
            GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
            float width = 1.1F;
            float height = 2.2F;
            Esp2DUtil.drawImage(new ResourceLocation("client   /IchHaseDich.png"), 1, 2, -2, -2);
            GlStateManager.enableDepth();
            GL11.glPopMatrix();
        }

        if (box) {
            RenderUtil.drawEntityESP(entity, red, green, blue, alpha, 1.0F, lineWidth);
        }

        if (fakeCorner) {
            RenderUtil.drawCornerESP(entity, red, green, blue);
        }

        if (fake2D) {
            RenderUtil.drawFake2DESP(entity, red, green, blue);
        }

        if (other2D) {
            x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
            y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY;
            z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
            GL11.glPushMatrix();
            GL11.glTranslated(x, y - 0.2, z);
            GL11.glScalef(0.03F, 0.03F, 0.03F);
            GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
            GlStateManager.disableDepth();
            Gui.drawRect(-20, -1, -26, 75, Color.BLACK.hashCode());
            Gui.drawRect(-21, 0, -25, 74, other2dcolor.getRGB());
            Gui.drawRect(20, -1, 26, 75, Color.BLACK.hashCode());
            Gui.drawRect(21, 0, 25, 74, other2dcolor.getRGB());
            Gui.drawRect(-20, -1, 21, 5, Color.BLACK.hashCode());
            Gui.drawRect(-21, 0, 24, 4, other2dcolor.getRGB());
            Gui.drawRect(-20, 70, 21, 75, Color.BLACK.hashCode());
            Gui.drawRect(-21, 71, 25, 74, other2dcolor.getRGB());
            GlStateManager.enableDepth();
            GL11.glPopMatrix();
        }

    }
}


package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventRender3D;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.KillAura;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.RenderUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

/**
 * Hit Mark – shows where KillAura rotations are aiming (with smooth + pulse animation)
 */
public class HitMark extends Module {

    public final ColorSetting color = new ColorSetting(1, "Color", this, new Color(255, 50, 50, 180));
    public final DoubleValue size = new DoubleValue(2, "Size", this, 0.12, 0.05, 0.4, 2);
    public final DoubleValue speed = new DoubleValue(3, "Anim Speed", this, 8.0, 1.0, 20.0, 1);
    public final BooleanValue pulse = new BooleanValue(4, "Pulse Animation", this, true);

    // Smooth position
    private double smoothX, smoothY, smoothZ;
    private boolean initialized = false;

    public HitMark() {
        super("HitMark", new Color(255, 80, 80), Categorys.RENDER);
    }

    @EventTarget
    public void onRender3D(EventRender3D e) {
        if (!this.isToggled() || mc.thePlayer == null || mc.theWorld == null) return;

        KillAura ka = mm.killAura;
        if (ka == null || !ka.isToggled()) return;

        EntityLivingBase target = KillAura.target;
        if (target == null) {
            initialized = false;
            return;
        }

        float yaw = ka.rots[0];
        float pitch = ka.rots[1];
        double distance = mc.thePlayer.getDistanceToEntity(target);

        // Player eye position
        double px = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * e.getPartialTicks();
        double py = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * e.getPartialTicks() + mc.thePlayer.getEyeHeight();
        double pz = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * e.getPartialTicks();

        // Target aim position
        double targetX = px - Math.sin(Math.toRadians(yaw)) * distance - mc.getRenderManager().viewerPosX;
        double targetY = py - Math.sin(Math.toRadians(pitch)) * distance - mc.getRenderManager().viewerPosY;
        double targetZ = pz + Math.cos(Math.toRadians(yaw)) * distance - mc.getRenderManager().viewerPosZ;

        // Smooth movement
        if (!initialized) {
            smoothX = targetX;
            smoothY = targetY;
            smoothZ = targetZ;
            initialized = true;
        } else {
            double factor = 1.0 / speed.getValue();
            smoothX += (targetX - smoothX) * factor;
            smoothY += (targetY - smoothY) * factor;
            smoothZ += (targetZ - smoothZ) * factor;
        }

        // Pulse animation (only if enabled)
        double s = size.getValue();
        if (pulse.getBoolean()) {
            double pulseValue = 0.7 + Math.sin(System.currentTimeMillis() / 180.0) * 0.3;
            s *= pulseValue;
        }

        AxisAlignedBB box = new AxisAlignedBB(
                smoothX - s, smoothY - s, smoothZ - s,
                smoothX + s, smoothY + s, smoothZ + s
        );

        Color c = color.getColor();

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        GlStateManager.color(c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, c.getAlpha() / 255f);
        RenderUtil.drawBoundingBox(box);

        // Reset color
        GlStateManager.color(1f, 1f, 1f, 1f);

        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        GL11.glPopAttrib();
    }

    @Override
    public void onDisable() {
        initialized = false;
    }
}
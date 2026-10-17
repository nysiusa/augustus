package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventRender3D;
import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.AntiBot;
import net.augustus.modules.combat.KillAura;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import net.augustus.utils.RenderUtil;
import net.augustus.utils.RainbowUtil;

public class TargetESP extends Module {
    private final java.util.ArrayList<EntityLivingBase> targets = new java.util.ArrayList<>();
    private final RainbowUtil rainbowUtil = new RainbowUtil();
    public StringValue mode = new StringValue(1, "Mode", this, "Raven", new String[]{"Raven", "Vape", "Jello"});
    public BooleanValue player = new BooleanValue(2, "Player", this, true);
    public BooleanValue mob = new BooleanValue(3, "Mob", this, true);
    public BooleanValue animal = new BooleanValue(4, "Animal", this, false);
    public BooleanValue invisible = new BooleanValue(5, "Invisible", this, false);
    public DoubleValue normalRed = new DoubleValue(6, "NormalRed", this, 100.0, 0.0, 255.0, 0);
    public DoubleValue normalGreen = new DoubleValue(7, "NormalGreen", this, 100.0, 0.0, 255.0, 0);
    public DoubleValue normalBlue = new DoubleValue(8, "NormalBlue", this, 190.0, 0.0, 255.0, 0);
    public DoubleValue normalAlpha = new DoubleValue(9, "NormalAlpha", this, 100.0, 0.0, 255.0, 0);
    public DoubleValue hitRed = new DoubleValue(10, "HitRed", this, 255.0, 0.0, 255.0, 0);
    public DoubleValue hitGreen = new DoubleValue(11, "HitGreen", this, 0.0, 0.0, 255.0, 0);
    public DoubleValue hitBlue = new DoubleValue(12, "HitBlue", this, 0.0, 0.0, 255.0, 0);
    public DoubleValue hitAlpha = new DoubleValue(13, "HitAlpha", this, 100.0, 0.0, 255.0, 0);
    public DoubleValue jelloRed = new DoubleValue(14, "JelloRed", this, 255.0, 0.0, 255.0, 0);
    public DoubleValue jelloGreen = new DoubleValue(15, "JelloGreen", this, 255.0, 0.0, 255.0, 0);
    public DoubleValue jelloBlue = new DoubleValue(16, "JelloBlue", this, 255.0, 0.0, 255.0, 0);
    public DoubleValue jelloAlpha = new DoubleValue(17, "JelloAlpha", this, 128.0, 0.0, 255.0, 0);
    public BooleanValue rainbow = new BooleanValue(18, "Rainbow", this, false);
    public DoubleValue rainbowSpeed = new DoubleValue(19, "RainbowSpeed", this, 55.0, 0.0, 1000.0, 0);
    public DoubleValue rainbowAlpha = new DoubleValue(20, "RainbowAlpha", this, 80.0, 0.0, 255.0, 0);
    public DoubleValue lineWidth = new DoubleValue(21, "LineWidth", this, 3.0, 0.0, 5.0, 1);
    public BooleanValue manualHit = new BooleanValue(22, "ManualHit", this, false);
    public BooleanValue killAuraSync = new BooleanValue(23, "KillAuraSync", this, false);

    public TargetESP() {
        super("TargetESP", new Color(50, 168, 82), Categorys.RENDER);
    }

    @EventTarget
    public void onEventTick(EventTick eventTick) {
        if (mc.theWorld != null) {
            this.setDisplayName("TargetESP " + mode.getSelected());
            targets.clear();
            if (killAuraSync.getBoolean()) {
                if (mm.killAura.isToggled() && mm.killAura.target != null) {
                    targets.add(mm.killAura.target);
                }
                return;
            }
            for (Object object : mc.theWorld.loadedEntityList) {
                if (object instanceof EntityLivingBase) {
                    EntityLivingBase entity = (EntityLivingBase) object;
                    if (manualHit.getBoolean() && entity.hurtTime <= 0) continue;
                    if (entity.isInvisible() && invisible.getBoolean()) {
                        if (entity instanceof EntityPlayer && player.getBoolean() && mc.thePlayer != entity) {
                            if (mm.antiBot.isToggled() && AntiBot.bots.contains((EntityPlayer) entity)) continue;
                            targets.add(entity);
                        } else if (entity instanceof EntityMob && mob.getBoolean()) {
                            targets.add(entity);
                        } else if (entity instanceof EntityAnimal && animal.getBoolean()) {
                            targets.add(entity);
                        }
                    } else if (!entity.isInvisible()) {
                        if (entity instanceof EntityPlayer && player.getBoolean() && mc.thePlayer != entity) {
                            if (mm.antiBot.isToggled() && AntiBot.bots.contains((EntityPlayer) entity)) continue;
                            targets.add(entity);
                        } else if (entity instanceof EntityMob && mob.getBoolean()) {
                            targets.add(entity);
                        } else if (entity instanceof EntityAnimal && animal.getBoolean()) {
                            targets.add(entity);
                        }
                    }
                }
            }
        }
    }

    @EventTarget
    public void onEventRender3D(EventRender3D eventRender3D) {
        if (rainbow.getBoolean()) {
            rainbowUtil.updateRainbow(
                rainbowSpeed.getValue() == 1000.0 ? (float) (rainbowSpeed.getValue() * 1.0E-5F) : (float) (rainbowSpeed.getValue() * 1.0E-6F),
                (int) rainbowAlpha.getValue()
            );
        }

        if (!targets.isEmpty()) {
            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glShadeModel(GL11.GL_SMOOTH);
            mc.entityRenderer.disableLightmap();

            for (EntityLivingBase target : targets) {
                GL11.glLineWidth((float) lineWidth.getValue());
                String selectedMode = mode.getSelected();
                switch (selectedMode) {
                    case "Raven":
                        renderRavenESP(target);
                        break;
                    case "Vape":
                        renderVapeESP(target);
                        break;
                    case "Jello":
                        renderJelloESP(target);
                        break;
                }
            }

            GL11.glShadeModel(GL11.GL_FLAT);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LINE_SMOOTH);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColor4f(1f, 1f, 1f, 1f);
            GL11.glPopMatrix();
            mc.entityRenderer.enableLightmap();
        }
    }

    private void renderRavenESP(EntityLivingBase target) {
        float hurtPercent = (float) target.hurtTime / 10.0F;
        float red, green, blue, alpha;
        if (rainbow.getBoolean() && hurtPercent == 0) {
            red = (float) rainbowUtil.getColor().getRed() / 255.0F;
            green = (float) rainbowUtil.getColor().getGreen() / 255.0F;
            blue = (float) rainbowUtil.getColor().getBlue() / 255.0F;
            alpha = (float) rainbowAlpha.getValue() / 255.0F;
        } else {
            red = blendColor((float) normalRed.getValue() / 255.0F, (float) hitRed.getValue() / 255.0F, hurtPercent);
            green = blendColor((float) normalGreen.getValue() / 255.0F, (float) hitGreen.getValue() / 255.0F, hurtPercent);
            blue = blendColor((float) normalBlue.getValue() / 255.0F, (float) hitBlue.getValue() / 255.0F, hurtPercent);
            alpha = blendColor((float) normalAlpha.getValue() / 255.0F, (float) hitAlpha.getValue() / 255.0F, hurtPercent);
        }

        RenderUtil.drawEntityESP(target, red, green, blue, alpha, 1.0F, (float) lineWidth.getValue());
    }

    private void renderVapeESP(EntityLivingBase target) {
        float hurtPercent = (float) target.hurtTime / 10.0F;
        float red, green, blue, alpha;
        if (rainbow.getBoolean() && hurtPercent == 0) {
            red = (float) rainbowUtil.getColor().getRed() / 255.0F;
            green = (float) rainbowUtil.getColor().getGreen() / 255.0F;
            blue = (float) rainbowUtil.getColor().getBlue() / 255.0F;
            alpha = (float) rainbowAlpha.getValue() / 255.0F;
        } else {
            red = blendColor((float) normalRed.getValue() / 255.0F, (float) hitRed.getValue() / 255.0F, hurtPercent);
            green = blendColor((float) normalGreen.getValue() / 255.0F, (float) hitGreen.getValue() / 255.0F, hurtPercent);
            blue = blendColor((float) normalBlue.getValue() / 255.0F, (float) hitBlue.getValue() / 255.0F, hurtPercent);
            alpha = blendColor((float) normalAlpha.getValue() / 255.0F, (float) hitAlpha.getValue() / 255.0F, hurtPercent);
        }

        double radius = target.width;
        double x = target.lastTickPosX + (target.posX - target.lastTickPosX) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
        double y = target.lastTickPosY + (target.posY - target.lastTickPosY) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY;
        double z = target.lastTickPosZ + (target.posZ - target.lastTickPosZ) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
        double eased = target.height - 0.2;

        for (int segments = 0; segments < 360; segments += 5) {
            double x1 = x - Math.sin(segments * Math.PI / 180F) * radius;
            double z1 = z + Math.cos(segments * Math.PI / 180F) * radius;
            double x2 = x - Math.sin((segments - 5) * Math.PI / 180F) * radius;
            double z2 = z + Math.cos((segments - 5) * Math.PI / 180F) * radius;

            GL11.glBegin(GL11.GL_QUADS);
            GL11.glColor4f(red, green, blue, alpha);
            GL11.glVertex3d(x1, y, z1);
            GL11.glVertex3d(x2, y, z2);
            GL11.glColor4f(red, green, blue, 0.0f);
            GL11.glVertex3d(x2, y + eased, z2);
            GL11.glVertex3d(x1, y + eased, z1);
            GL11.glEnd();
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glColor4f(red, green, blue, alpha);
            GL11.glVertex3d(x2, y + eased, z2);
            GL11.glVertex3d(x1, y + eased, z1);
            GL11.glEnd();
        }
    }

    private void renderJelloESP(EntityLivingBase target) {
        float red = rainbow.getBoolean() ? (float) rainbowUtil.getColor().getRed() / 255.0F : (float) jelloRed.getValue() / 255.0F;
        float green = rainbow.getBoolean() ? (float) rainbowUtil.getColor().getGreen() / 255.0F : (float) jelloGreen.getValue() / 255.0F;
        float blue = rainbow.getBoolean() ? (float) rainbowUtil.getColor().getBlue() / 255.0F : (float) jelloBlue.getValue() / 255.0F;
        float alpha = rainbow.getBoolean() ? (float) rainbowAlpha.getValue() / 255.0F : (float) jelloAlpha.getValue() / 255.0F;

        int drawTime = (int) (System.currentTimeMillis() % 2000);
        boolean drawMode = drawTime > 1000;
        float drawPercent = drawTime / 1000f;

        if (!drawMode) {
            drawPercent = 1 - drawPercent;
        } else {
            drawPercent -= 1;
        }

        drawPercent = drawPercent * 2;

        if (drawPercent < 1) {
            drawPercent = 0.5f * drawPercent * drawPercent * drawPercent;
        } else {
            float f = drawPercent - 2;
            drawPercent = 0.5f * (f * f * f + 2);
        }

        double radius = target.width;
        double height = target.height + 0.1;
        double x = target.lastTickPosX + (target.posX - target.lastTickPosX) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
        double y = target.lastTickPosY + (target.posY - target.lastTickPosY) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY + height * drawPercent;
        double z = target.lastTickPosZ + (target.posZ - target.lastTickPosZ) * mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
        double eased = (height / 3) * ((drawPercent > 0.5) ? 1 - drawPercent : drawPercent) * (drawMode ? -1 : 1);

        for (int segments = 0; segments < 360; segments += 5) {
            double x1 = x - Math.sin(segments * Math.PI / 180F) * radius;
            double z1 = z + Math.cos(segments * Math.PI / 180F) * radius;
            double x2 = x - Math.sin((segments - 5) * Math.PI / 180F) * radius;
            double z2 = z + Math.cos((segments - 5) * Math.PI / 180F) * radius;

            GL11.glBegin(GL11.GL_QUADS);
            GL11.glColor4f(red, green, blue, 0.0f);
            GL11.glVertex3d(x1, y + eased, z1);
            GL11.glVertex3d(x2, y + eased, z2);
            GL11.glColor4f(red, green, blue, alpha);
            GL11.glVertex3d(x2, y, z2);
            GL11.glVertex3d(x1, y, z1);
            GL11.glEnd();
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glColor4f(red, green, blue, alpha);
            GL11.glVertex3d(x2, y, z2);
            GL11.glVertex3d(x1, y, z1);
            GL11.glEnd();
        }
    }

    private float blendColor(float normal, float hit, float percent) {
        return normal * (1.0F - percent) + hit * percent;
    }
}
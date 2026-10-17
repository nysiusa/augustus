package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.events.EventMove;
import net.augustus.events.EventRender3D;
import net.augustus.events.EventSilentMove;
import net.augustus.events.EventUpdate;
import net.augustus.events.EventWorld;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.BooleansSetting;
import net.augustus.settings.Setting;
import net.augustus.settings.StringValue;
import net.augustus.utils.CustomRenderUtil;
import net.augustus.utils.RotationUtil;
import net.augustus.utils.skid.gothaj.EntityUtils;
import net.augustus.utils.skid.gothaj.Timer;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBow;

public class BowAimBot extends Module {
    public Timer timer = new Timer();
    public EntityLivingBase target;
    public boolean cancel;
    public float velocity;
    public BooleanValue throughWalls = new BooleanValue(1, "Ai,ThroughWalls", this, true);
    public BooleanValue invs = new BooleanValue(3, "AimInvisibles", this, true);
    public BooleanValue deads = new BooleanValue(2, "AimDeads", this, true);
    public StringValue moveMode = new StringValue(4, "MoveMode", this, "Silent", new String[]{"Strict", "Silent"});
    public BooleanValue auto3rd = new BooleanValue(5, "Auto3rd", this, true);
    public BooleanValue tracers = new BooleanValue(6, "Tracers", this, true);
    public BooleanValue esp = new BooleanValue(7, "ESP", this, true);
    public BooleansSetting showTarget;
    CustomRenderUtil customRenderUtil;
    private int lastPer;

    public void onDisable() {
        RotationUtil.customRots = false;
        this.lastPer = 0;
    }

    public void onEnable() {
        RotationUtil.customRots = false;
        this.lastPer = 0;
    }

    @EventTarget
    public void onWorld(EventWorld eventWorld) {
        RotationUtil.customRots = false;
        this.lastPer = 0;
    }

    public BowAimBot() {
        super("BowAimBot", Color.RED, Categorys.COMBAT);
        this.showTarget = new BooleansSetting(524356, "ShowTarget", this, new Setting[]{this.tracers, this.esp});
        this.customRenderUtil = new CustomRenderUtil();
        this.lastPer = 0;
    }

    @EventTarget
    public void onUpdate(EventUpdate e) {
        this.target = EntityUtils.getTarget(80.0, "switch", "Single", 400, mm.teams.isToggled(), this.throughWalls.getBoolean(), this.invs.getBoolean(), this.deads.getBoolean());
        if (mc.thePlayer.getHeldItem() == null) {
            this.target = null;
            if (this.cancel) {
                RotationUtil.customRots = false;
                this.cancel = false;
            }

            this.resetPer();
        } else if (mc.thePlayer.getHeldItem().getItem() == null) {
            this.target = null;
            if (this.cancel) {
                RotationUtil.customRots = false;
                this.cancel = false;
            }

            this.resetPer();
        } else if (!(mc.thePlayer.getHeldItem().getItem() instanceof ItemBow)) {
            this.target = null;
            if (this.cancel) {
                RotationUtil.customRots = false;
                this.cancel = false;
            }

            this.resetPer();
        } else if (!mc.thePlayer.isUsingItem()) {
            this.target = null;
            if (this.cancel) {
                RotationUtil.customRots = false;
                this.cancel = false;
            }

            this.resetPer();
        } else if (mc.thePlayer.getItemInUseDuration() <= 1) {
            this.target = null;
            if (this.cancel) {
                RotationUtil.customRots = false;
                this.cancel = false;
            }

            this.resetPer();
        } else if (this.target == null) {
            this.resetPer();
        } else {
            this.changePer();
            this.cancel = true;
            float[] rots = this.getBowRotations(this.target);
            RotationUtil.customRots = true;
            RotationUtil.serverYaw = rots[0];
            RotationUtil.serverPitch = rots[1];
        }
    }

    @EventTarget
    public void onMove(EventMove e) {
        if (this.target != null && this.moveMode.getSelected().equalsIgnoreCase("Strict")) {
            e.setYaw(mc.thePlayer.correctYaw(RotationUtil.serverYaw));
            mc.thePlayer.setRotation(RotationUtil.serverYaw, RotationUtil.serverPitch);
        }

    }

    @EventTarget
    public void onSilentMove(EventSilentMove e) {
        if (this.target != null && this.moveMode.getSelected().equalsIgnoreCase("Silent")) {
            e.setYaw(mc.thePlayer.correctYaw(RotationUtil.serverYaw));
            mc.thePlayer.setRotation(RotationUtil.serverYaw, RotationUtil.serverPitch);
            e.setSilent(true);
        }

    }

    public float[] getBowRotations(EntityLivingBase entity) {
        this.velocity = (float)(72000 - mc.thePlayer.getItemInUseCount()) / 20.0F;
        this.velocity = (this.velocity * this.velocity + this.velocity * 2.0F) / 3.0F;
        if (this.velocity > 1.0F) {
            this.velocity = 1.0F;
        }

        double d = (double)mc.thePlayer.getDistanceToEntity(entity) / 2.5;
        double posX = this.target.posX + (this.target.posX - this.target.prevPosX) * d - mc.thePlayer.posX;
        double posY = this.target.posY + (this.target.posY - this.target.prevPosY) * 1.0 + (double)this.target.height * 0.5 - mc.thePlayer.posY - (double)mc.thePlayer.getEyeHeight();
        double posZ = this.target.posZ + (this.target.posZ - this.target.prevPosZ) * d - mc.thePlayer.posZ;
        float yaw = 0.0F;
        float pitch = 0.0F;
        yaw = (float)Math.toDegrees(Math.atan2(posZ, posX)) - 90.0F;
        double hDistance = Math.sqrt(posX * posX + posZ * posZ);
        double hDistanceSq = hDistance * hDistance;
        float g = 0.006F;
        float velocitySq = this.velocity * this.velocity;
        float velocityPow4 = velocitySq * velocitySq;
        float neededPitch = (float)(-Math.toDegrees(Math.atan(((double)velocitySq - Math.sqrt((double)velocityPow4 - (double)g * ((double)g * hDistanceSq + 2.0 * posY * (double)velocitySq))) / ((double)g * hDistance))));
        if (Float.isNaN(neededPitch)) {
            return RotationUtil.getRotations(entity, 0.0, 0.0, 0.0);
        } else {
            pitch = neededPitch;
            return new float[]{yaw, pitch};
        }
    }

    public void changePer() {
        if (this.auto3rd.getBoolean() && mc.gameSettings.thirdPersonView != 1) {
            this.lastPer = mc.gameSettings.thirdPersonView;
            mc.gameSettings.thirdPersonView = 1;
        }

    }

    public void resetPer() {
        if (this.lastPer != -1) {
            mc.gameSettings.thirdPersonView = this.lastPer;
            this.lastPer = -1;
        }

    }

    @EventTarget
    public void onRender3D(EventRender3D e) {
        if (this.target != null) {
            if (this.tracers.getBoolean()) {
                this.customRenderUtil.renderTracers(this.target, 1.0F, 0.0F, 0.0F, 1.0F, 20.0F, false);
            }

            if (this.esp.getBoolean()) {
                this.customRenderUtil.renderESP(this.target, 0.0F, 1.0F, 1.0F, 1.0F, 4.0F, true, true, true, false, true, false, false, false);
            }

        }
    }
}

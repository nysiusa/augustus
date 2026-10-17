package net.augustus.modules.combat;

import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.RandomUtil;
import net.augustus.utils.skid.tenacity.TimerUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import java.awt.*;

public class AutoRod extends Module {

    private final TimerUtil rodTimer = new TimerUtil();
    private final TimerUtil switchBackTimer = new TimerUtil();
    private boolean usingRod = false;
    private int originalSlot = -1;

    public DoubleValue rodRangeMin = new DoubleValue(1, "MinRodRange", this, 4.0, 0.0, 15.0, 1);
    public DoubleValue rodRangeMax = new DoubleValue(2, "MaxRodRange", this, 8.0, 0.0, 15.0, 1);
    public DoubleValue rodDelayMin = new DoubleValue(3, "MinDelay", this, 100.0, 0.0, 1000.0, 0);
    public DoubleValue rodDelayMax = new DoubleValue(4, "MaxDelay", this, 200.0, 0.0, 1000.0, 0);
    public DoubleValue switchBackDelay = new DoubleValue(5, "SwitchBackDelay", this, 100.0, 0.0, 1000.0, 0);
    public BooleanValue resetSlot = new BooleanValue(6, "ResetSlot", this, true);
    public BooleanValue onlyInCombat = new BooleanValue(7, "OnlyInCombat", this, false);
    public BooleanValue onlyKillAura = new BooleanValue(8, "OnlyKillAura", this, false);

    public AutoRod() {
        super("AutoRod", Color.BLACK, Categorys.COMBAT);
    }

    @EventTarget
    public void onEventTick(EventTick event) {
        if (!this.isToggled() || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }

        if (onlyInCombat.getBoolean() && !isInCombat()) {
            return;
        }

        if (onlyKillAura.getBoolean() && (mm.killAura == null || !mm.killAura.isToggled())) {
            return;
        }

        EntityLivingBase target = mm.killAura != null ? mm.killAura.target : null;
        if (target == null) {
            return;
        }

        double distance = mc.thePlayer.getDistanceToEntity(target);
        if (distance < rodRangeMin.getValue() || distance > rodRangeMax.getValue()) {
            return;
        }

        int rodSlot = findFishingRod();
        if (rodSlot == -1) {
            return;
        }

        if (!usingRod && rodTimer.hasTimeElapsed((long) RandomUtil.nextFloat(rodDelayMin.getValue(), rodDelayMax.getValue()))) {
            originalSlot = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = rodSlot;
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem());
            usingRod = true;
            rodTimer.reset();
        }

        if (usingRod && switchBackTimer.hasTimeElapsed((long) switchBackDelay.getValue())) {
            if (resetSlot.getBoolean() && originalSlot != -1) {
                mc.thePlayer.inventory.currentItem = originalSlot;
            }
            usingRod = false;
            switchBackTimer.reset();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        usingRod = false;
        originalSlot = -1;
        rodTimer.reset();
        switchBackTimer.reset();
    }


    private int findFishingRod() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ItemFishingRod) {
                return i;
            }
        }
        return -1;
    }


    private boolean isInCombat() {
        return false;
    }
}
package net.augustus.modules.player;

import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventUpdate;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.movement.Timer;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.skid.gothaj.InventoryUtils;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.block.BlockAir;
import net.minecraft.client.gui.GuiOverlayDebug;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import java.awt.*;

public class AutoWeapon extends Module {
    private BooleanValue switchBack = new BooleanValue(4104, "SwitchBack", this, true);
    public Timer timer = new Timer();
    private boolean isAttacking = false;
    private int lastSlot = -3;

    public AutoWeapon() {
        super("AutoWeapon", new Color(237, 237, 0), Categorys.PLAYER);
    }

    @EventTarget
    public void onEventUpdate(EventUpdate eventUpdate) {
        if (this.isAttacking) {
            if (mc.thePlayer.getHeldItem() != this.bestWeapon()) {
                this.lastSlot = mc.thePlayer.inventory.currentItem;
            }

            for(int i = 36; i < 45; ++i) {
                if (mc.thePlayer.inventoryContainer.getSlot(i).getStack() != null && mc.thePlayer.inventoryContainer.getSlot(i).getStack() == this.bestWeapon() && mc.thePlayer.inventory.currentItem != i - 36) {
                    if (mc.thePlayer.inventory.currentItem != i - 36) {
                        mc.thePlayer.inventory.currentItem = i - 36;
                    }

                    InventoryUtils.timer.reset();
                    break;
                }
            }

            this.isAttacking = false;
        } else if ((this.lastSlot >= 0 && !mc.thePlayer.isSwingInProgress || !(GuiOverlayDebug.lookingAtBlock instanceof BlockAir) && GuiOverlayDebug.lookingAtBlock != null) && this.lastSlot >= 0 && this.switchBack.getBoolean()) {
            mc.thePlayer.inventory.currentItem = this.lastSlot;
            this.lastSlot = -2;
        }

    }

    @EventTarget
    public void onEventAttackEntity(EventAttackEntity eventAttackEntity) {
        this.isAttacking = true;
    }

    public ItemStack bestWeapon() {
        ItemStack bestWeapon = null;
        float itemDamage = -1.0F;

        for(int i = 36; i < 45; ++i) {
            if (mc.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
                ItemStack is = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                if (is.getItem() instanceof ItemSword || is.getItem() instanceof ItemAxe || is.getItem() instanceof ItemPickaxe) {
                    float toolDamage = this.getItemDamage(is);
                    if (toolDamage >= itemDamage) {
                        itemDamage = this.getItemDamage(is);
                        bestWeapon = is;
                    }
                }
            }
        }

        return bestWeapon;
    }

    public float getItemDamage(ItemStack itemStack) {
        float damage = InventoryUtils.getToolMaterialRating(itemStack, true);
        damage += (float) EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, itemStack) * 1.25F;
        damage += (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, itemStack) * 0.5F;
        damage += (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) * 0.01F;
        damage += (float)(itemStack.getMaxDamage() - itemStack.getItemDamage()) * 1.0E-12F;
        if (itemStack.getItem() instanceof ItemSword) {
            damage += 0.2F;
        }

        return damage;
    }

    public void onEnable() {
        super.onEnable();
        this.isAttacking = false;
    }

    public void onDisable() {
        super.onDisable();
        this.isAttacking = false;
    }
}


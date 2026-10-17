//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package net.augustus.modules.combat;

import java.awt.Color;
import java.util.Iterator;
import net.augustus.events.EventTick;
import net.augustus.events.EventUpdate;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.MidClick;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.RotationUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TimeUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.BlockPos;

public class AutoProjectile extends Module {
    public final StringValue mode = new StringValue(3, "Mode", this, "Noraml", new String[]{"Noraml", "Legit"});
    public final DoubleValue range = new DoubleValue(22134, "Range", this, 8.0, 1.0, 20.0, 0);
    public final BooleanValue rightClickThrow = new BooleanValue(22716, "RightClickThrow", this, true);
    public final BooleanValue noUsing = new BooleanValue(13211, "NoWhenConsume", this, true);
    public final DoubleValue throwDelay = new DoubleValue(3113, "Delay", this, 420.0, 50.0, 2000.0, 0);
    public final BooleanValue predict = new BooleanValue(2331, "Predict", this, true);
    public final BooleanValue onlyKillAura = new BooleanValue(2, "OnlyKillAura", this, true);
    public final BooleanValue friendCheck = new BooleanValue(1, "FriendCheck", this, false);
    public final BooleanValue teamsCheck = new BooleanValue(4, "TeamsCheck", this, false);
    public final BooleanValue AutoThrowthing = new BooleanValue(112199, "AutoThrow", this, false);
    public final BooleanValue AutoRod = new BooleanValue(112200, "AutoRod", this, false);
    private final RotationUtil rotationUtil = new RotationUtil();
    private TimeUtil throwTimer = new TimeUtil();
    private TimeUtil projectilePullTimer = new TimeUtil();
    private boolean rot = false;
    private boolean click = false;
    private int tick = 0;
    private int ticks = 0;
    private int d = 0;
    private int dd = 0;
    private int delay = 0;
    private final TimeHelper timeHelper = new TimeHelper();
    private final TimeHelper timeHelper2 = new TimeHelper();
    private boolean rod = true;
    private float[] rots = new float[2];
    private float[] lastRots = new float[2];

    public AutoProjectile() {
        super("AutoProjectile", new Color(82, 186, 74), Categorys.COMBAT);
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        if (this.mode.getSelected().equalsIgnoreCase("Legit")) {
            this.AutoThrowthing.setVisible(true);
            this.AutoRod.setVisible(true);
            if (mm.killAura.isToggled() && (double)mc.thePlayer.getDistanceToEntity(KillAura.target) > mm.killAura.rangeSetting.getValue() && this.AutoThrowthing.getBoolean() && this.throwablethings() != -1) {
                mc.thePlayer.inventory.currentItem = this.throwablethings();
                ++this.d;
                if (!mc.thePlayer.inventoryContainer.getSlot(this.throwablethings() + 36).getStack().getItem().equals(Item.getItemById(344)) && !mc.thePlayer.inventoryContainer.getSlot(this.throwablethings() + 36).getStack().getItem().equals(Item.getItemById(332))) {
                    this.rod = true;
                } else if (this.d == 10 || KillAura.target.hurtTime == 9) {
                    this.rod = false;
                    mc.rightClickMouse();
                    this.d = 0;
                }
            }

            if (mm.killAura.targets == null) {
                this.d = 0;
            }

            if (mm.killAura.isToggled() && (double)mc.thePlayer.getDistanceToEntity(KillAura.target) > mm.killAura.rangeSetting.getValue() && this.AutoRod.getBoolean() && this.rodfindmoment() != -1 && this.rod) {
                mc.thePlayer.inventory.currentItem = this.rodfindmoment();
                if (mc.thePlayer.inventoryContainer.getSlot(this.rodfindmoment() + 36).getStack().getItem().equals(Item.getItemById(346))) {
                    ++this.dd;
                    if (this.dd == 0) {
                        mc.rightClickMouse();
                    }

                    if (this.dd == this.delay) {
                        this.dd = -1;
                    }

                    if (mc.thePlayer.getDistanceToEntity(KillAura.target) <= 8.0F) {
                        this.delay = 15;
                    } else if (mc.thePlayer.getDistanceToEntity(KillAura.target) <= 8.0F) {
                        this.delay = 12;
                    } else if (mc.thePlayer.getDistanceToEntity(KillAura.target) <= 7.0F) {
                        this.delay = 10;
                    } else if (mc.thePlayer.getDistanceToEntity(KillAura.target) <= 6.0F) {
                        this.delay = 8;
                    } else if (mc.thePlayer.getDistanceToEntity(KillAura.target) <= 5.0F) {
                        this.delay = 5;
                    }
                }
            }
        }

    }

    @EventTarget
    public void onEventTick(EventTick event) {
        if (this.mode.getSelected().equalsIgnoreCase("Noraml")) {
            if (this.onlyKillAura.getBoolean() && !mm.killAura.isToggled()) {
                return;
            }

            if (mc.thePlayer != null && mc.theWorld != null && (!this.noUsing.getBoolean() || !mc.thePlayer.isUsingItem() || !(mc.thePlayer.getHeldItem().getItem() instanceof ItemFood)) && !mm.killAura.isScaffoldToggled()) {
                int projectile = this.findProjectile(36, 45);
                if (projectile != -1) {
                    if (this.rot) {
                        this.throwProjectile();
                        this.rot = false;
                    }

                    if (KillAura.target == null) {
                        if (this.throwTimer.hasReached((long)this.throwDelay.getValue()) || GameSettings.isKeyDown(mc.gameSettings.keyBindUseItem) && !this.click && this.rightClickThrow.getBoolean()) {
                            EntityLivingBase entity = null;
                            Iterator var4 = mc.theWorld.loadedEntityList.iterator();

                            label92:
                            while(true) {
                                Object e;
                                EntityPlayer player;
                                do {
                                    do {
                                        do {
                                            do {
                                                do {
                                                    if (!var4.hasNext()) {
                                                        if (entity == null || entity.getEntityId() == mc.thePlayer.getEntityId()) {
                                                            return;
                                                        }

                                                        double multiplier = (double)mc.thePlayer.getDistanceToEntity(entity) / 1.25;
                                                        double deltaX = (entity.posX - entity.lastTickPosX) * multiplier;
                                                        double deltaZ = (entity.posZ - entity.lastTickPosZ) * multiplier;
                                                        double targetPosX = entity.posX + deltaX;
                                                        double targetPosZ = entity.posZ + deltaZ;
                                                        double targetPosY = entity.posY + (double)entity.getEyeHeight() - 0.4;
                                                        float[] result = RotationUtil.getRotationsToPosition(targetPosX, targetPosY, targetPosZ);
                                                        if (result == null) {
                                                            return;
                                                        }

                                                        this.setRotation(result);
                                                        this.rot = true;
                                                        this.throwTimer.reset();
                                                        break label92;
                                                    }

                                                    e = var4.next();
                                                } while(!(e instanceof EntityPlayer));
                                            } while(((EntityPlayer)e).getEntityId() < 0);
                                        } while(!((double)mc.thePlayer.getDistanceToEntity((EntityLivingBase)e) < this.range.getValue()));

                                        player = (EntityPlayer)e;
                                    } while(!this.friendCheck.getBoolean());
                                } while(!mm.midClick.noFiends && MidClick.friends.contains(player.getName()));

                                entity = (EntityLivingBase)e;
                            }
                        }

                        this.click = GameSettings.isKeyDown(mc.gameSettings.keyBindUseItem);
                    }
                }
            }
        }

    }

    private void throwProjectile() {
        int projectile = this.findProjectile(36, 45);
        if (projectile != -1) {
            mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(projectile - 36));
            mc.getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventoryContainer.getSlot(projectile).getStack()));
            mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
            KillAura killaura = mm.killAura;
            if (killaura != null && (mc.thePlayer.isUsingItem() || KillAura.ssBlocking)) {
                mc.getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
            }

            this.projectilePullTimer.reset();
        }

    }

    private int findProjectile(int startSlot, int endSlot) {
        for(int i = startSlot; i < endSlot; ++i) {
            if (mc.thePlayer != null) {
                ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                if (stack != null && (stack.getItem() == Items.snowball || stack.getItem() == Items.egg)) {
                    return i;
                }
            }
        }

        return -1;
    }

    public void setRotation(float[] rotation) {
        if (!Double.isNaN((double)rotation[0]) && !Double.isNaN((double)rotation[1]) && !(rotation[1] > 90.0F) && !(rotation[1] < -90.0F)) {
            mc.thePlayer.rotationYaw = rotation[0];
            mc.thePlayer.rotationPitch = rotation[1];
        }

    }

    private int getSlotBucket() {
        for(int i = 36; i < mc.thePlayer.inventoryContainer.inventorySlots.size(); ++i) {
            ItemStack itemStack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (itemStack != null && itemStack.getItem() == Item.getItemById(325)) {
                return i - 36;
            }
        }

        return -1;
    }

    private int rodfindmoment() {
        for(int i = 36; i < mc.thePlayer.inventoryContainer.inventorySlots.size(); ++i) {
            ItemStack itemStack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (itemStack != null && itemStack.getItem() == Item.getItemById(346)) {
                return i - 36;
            }
        }

        return -1;
    }

    private int throwablethings() {
        for(int i = 36; i < mc.thePlayer.inventoryContainer.inventorySlots.size(); ++i) {
            ItemStack itemStack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (itemStack != null && (itemStack.getItem() == Item.getItemById(332) || itemStack.getItem() == Item.getItemById(344))) {
                return i - 36;
            }
        }

        return -1;
    }

    private boolean isValidBlock(BlockPos blockPos) {
        if (blockPos == null) {
            return false;
        } else {
            Block block = mc.theWorld.getBlockState(blockPos).getBlock();
            IBlockState iblockstate = mc.theWorld.getBlockState(blockPos);
            return block.equals(Block.getBlockById(9)) && (Integer)iblockstate.getValue(BlockLiquid.LEVEL) == 0;
        }
    }

    private void setRotation() {
        if (mc.currentScreen == null && (!mm.killAura.isToggled() || KillAura.target == null)) {
            mc.thePlayer.rotationYaw = this.rots[0];
            mc.thePlayer.rotationPitch = this.rots[1];
            mc.thePlayer.prevRotationYaw = this.lastRots[0];
            mc.thePlayer.prevRotationPitch = this.lastRots[1];
        }

    }

    private void setPitch() {
        if (mc.currentScreen == null && (!mm.killAura.isToggled() || KillAura.target == null)) {
            mc.thePlayer.rotationPitch = this.rots[1];
            mc.thePlayer.prevRotationPitch = this.lastRots[1];
        }

    }

    private int getSlotWaterBucket() {
        for(int i = 36; i < mc.thePlayer.inventoryContainer.inventorySlots.size(); ++i) {
            ItemStack itemStack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (itemStack != null && itemStack.getItem() == Item.getItemById(326)) {
                return i - 36;
            }
        }

        return -1;
    }

    public void onDisable() {
        this.throwTimer.reset();
        this.projectilePullTimer.reset();
    }
}

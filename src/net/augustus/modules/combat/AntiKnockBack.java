package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;

import net.augustus.events.*;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.LogUtil;
import net.augustus.utils.TimeHelper;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class AntiKnockBack extends Module {
   private final TimeHelper timeHelper = new TimeHelper();
   private final TimeHelper timeDelay = new TimeHelper();
   private final ArrayList<Packet> packets = new ArrayList<>();
   public StringValue mode = new StringValue(1, "Mode", this, "Legit", new String[]{"Legit","Intave", "IntaveOther","Other","Polar","PolarOther"});

   //intave
   public StringValue intaveothermode = new StringValue(2,"IntaveOther",this,"IntaveBlant",new String[]{"IntaveBlant","IntaveCustom","IntaveStrong","BadStrong"});

   //polar
   public StringValue polarothermode = new StringValue(3,"PolarOther",this,"SetXZ",new String[]{"SetXZ","UnderBlock"});

   //other
   public StringValue othermode = new StringValue(4,"OtherMode(NoneMode",this, "None",new String[]{"None","LookYouMOM?"});

   //modeSetting
   //intaveother
   //intaveCustom
   public DoubleValue intaveCustom_XZMotion = new DoubleValue(5,"XZMotion",this,0.66F,0F,1F,1);
   public DoubleValue intaveCustom_MaxHurtTime = new DoubleValue(6,"MaxHurtTime",this,6,0,10,0);
   public DoubleValue intaveCustom_MinHurtTime = new DoubleValue(7,"MinHurtTime",this,6,0,10,0);
   public BooleanValue intaveCustom_objectMouseOver = new BooleanValue(8,"OnjectMouseOver",this,true);
   public BooleanValue intaveCustom_forward = new BooleanValue(9,"Forward",this,true);
   public BooleanValue intaveCustom_swingInProgress = new BooleanValue(10,"SwingInProgress",this,true);
   public BooleanValue intaveCustom_sprint = new BooleanValue(11,"Sprint",this,true);
   public BooleanValue intaveCustom_noGui = new BooleanValue(12,"NoInGuiJump",this,true);
   public BooleanValue intaveCustom_jump = new BooleanValue(13,"Jump",this,true);
   public BooleanValue intaveCustom_reduceY = new BooleanValue(14,"ReduceY",this,false);
   public DoubleValue intaveCustom_reduceYValue = new DoubleValue(15,"ReduceYValue",this,0.99F,0F,1F,2);
   public BooleanValue intaveCustom_OnHurt = new BooleanValue(16,"OnHurt",this,true);

   public BooleanValue hitBug = new BooleanValue(11, "HitBug", this, false);
   public BooleanValue debug = new BooleanValue(17,"DeBug",this,false);
   public Vec3 position = new Vec3(0.0, 0.0, 0.0);

   public AntiKnockBack() {
      super("AntiKnockBack", new Color(83, 102, 109, 255), Categorys.COMBAT);
   }

   //intave
   public int jumped;
   //intaveBlant
   public boolean blockVelocity;
   public boolean isWorking;
   //legit
   public int ticks;

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @EventTarget
   public void onEventReadPacket(EventReadPacket eventReadPacket) {
      Packet packet = eventReadPacket.getPacket();


      if (packet instanceof S29PacketSoundEffect && this.hitBug.getBoolean()) {
         S29PacketSoundEffect soundEffect = (S29PacketSoundEffect)packet;
         if (soundEffect.getSoundName().equalsIgnoreCase("game.player.hurt") || soundEffect.getSoundName().equalsIgnoreCase("game.player.die")) {
            eventReadPacket.setCanceled(true);
         }
      }

   }

   @EventTarget
   public void onAttackEntity(EventAttackEntity e) {
      if (this.mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveBlant")) {
            this.mc.thePlayer.setSprinting(false);
            EntityPlayerSP var10000 = this.mc.thePlayer;
            var10000.motionX *= 0.6;
            var10000 = this.mc.thePlayer;
            var10000.motionZ *= 0.6;
            this.blockVelocity = false;
         }
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveCustom")) {
            if (intaveCustom_objectMouseOver.getBoolean() && mc.objectMouseOver.entityHit != null && mc.objectMouseOver.entityHit == mc.thePlayer) {
               return;
            }

            if (!intaveCustom_OnHurt.getBoolean() || mc.thePlayer.hurtTime != 0) {
               if (mc.thePlayer.onGround && intaveCustom_jump.getBoolean()) {
                  mc.gameSettings.keyBindJump.pressed = true;
               } else {
                  mc.gameSettings.keyBindJump.pressed = false;
               }

               if (mc.thePlayer.hurtTime >= intaveCustom_MinHurtTime.getValue() && mc.thePlayer.hurtTime <= intaveCustom_MaxHurtTime.getValue() &&
                       (!intaveCustom_forward.getBoolean() || mc.gameSettings.keyBindForward.pressed) &&
                       (!intaveCustom_swingInProgress.getBoolean() || mc.thePlayer.isSwingInProgress) &&
                       (!intaveCustom_sprint.getBoolean() || mc.thePlayer.isSprinting()) &&
                       (!intaveCustom_noGui.getBoolean() || mc.currentScreen == null)) {
                  if (intaveCustom_reduceY.getBoolean()) {
                     mc.thePlayer.motionY *= intaveCustom_reduceYValue.getValue();
                  }
                  mc.thePlayer.motionZ *= intaveCustom_XZMotion.getValue();
                  mc.thePlayer.motionX *= intaveCustom_XZMotion.getId();
                  if (debug.getBoolean()) {
                     LogUtil.addChatMessage("[GugustusRecode/MotionDebug] :  " + this.intaveCustom_XZMotion.getValue());
                  }
               }
            }
         }
      }
   }
   @EventTarget
   public void onSendPacket(EventSendPacket eventSendPacket) {
      Packet packet = eventSendPacket.getPacket();

   }

   @EventTarget
   public void onEventAttack(EventClickKillAura event) {
      if (mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("BadStrong")) {
            if (mc.thePlayer.hurtTime != 0) {
               if (mc.thePlayer.hurtTime == 5 && mc.thePlayer.isSwingInProgress && mc.thePlayer.motionY >= 0.001) {
                  mc.thePlayer.motionX *= mc.thePlayer.motionX - mc.thePlayer.motionY / 0.8989999999999999;
                  mc.thePlayer.motionZ *= mc.thePlayer.motionZ - mc.thePlayer.motionY / 0.8989999999999999;
                  if (mc.thePlayer.onGround) mc.thePlayer.motionY = 0.42;
               }
            }
         }
      }
   }

   public void onKnockBakc(EventKnockBack e) {
      if (this.mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveBlant")) {
            e.setReduceY(true);
         }
      }
   }

   @EventTarget
   public void onMove(EventMoveButton e) {
      if (this.mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveBlant")) {
            e.forward = true;
         }
      }
   }
   @EventTarget
   public void onEventSilentMove(EventSilentMove eventSilentMove) {

   }

   @EventTarget
   public void onReceivePacket(EventReceivePacket e) {
      S12PacketEntityVelocity packet;
      Packet p = e.getPacket();
      if (this.mode.getSelected().equalsIgnoreCase("PolarOther")) {
         if (this.polarothermode.getSelected().equalsIgnoreCase("UnderBlock")) {
            Packet<?> packet1 = e.getPacket();
            AxisAlignedBB axisAlignedBB = mc.thePlayer.getEntityBoundingBox().offset(0.0, 1.0, 0.0);

            if (!mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, axisAlignedBB).isEmpty()) {
               if (packet1 instanceof S12PacketEntityVelocity) {
                  e.setCancelled();
                  mc.thePlayer.motionY = ((S12PacketEntityVelocity) packet1).getMotionY() / 8000.0;
               }
            }
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveBlant")) {
            packet = (S12PacketEntityVelocity)p;
            if (packet.getEntityID() == this.mc.thePlayer.getEntityId()) {
               this.isWorking = true;
               return;
            }
         }
      }
     if (this.mode.getSelected().equalsIgnoreCase("Intave")) {
        if (mc.thePlayer.hurtTime == 9) {
           if (++this.jumped % 2 == 0 && mc.thePlayer.onGround && mc.thePlayer.isSprinting() && mc.currentScreen == null) {
              mc.gameSettings.keyBindJump.pressed = true;
              this.jumped = 0;
           }
        } else {
           mc.gameSettings.keyBindJump.pressed = GameSettings.isKeyDown(mc.gameSettings.keyBindJump);
        }
     }
   }
   @EventTarget
   public void onEventPostMotion(EventPostMotion eventPostMotion) {

   }

   @EventTarget
   public void onEventUpdate(EventUpdate eventUpdate) {
      this.setDisplayName(this.getName() + " §7" + this.mode.getSelected());
      if (this.mode.getSelected().equalsIgnoreCase("IntaveOther")) {
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveStrong")) {
            if (mc.thePlayer.hurtTime >= 9 && mc.thePlayer.hurtTime <= 10 && mc.thePlayer.isSwingInProgress && mc.gameSettings.keyBindForward.pressed) {
               if (mc.thePlayer.onGround) {
                  mc.thePlayer.motionX *= 0.898;
                  mc.thePlayer.motionZ *= 0.898;
               }
            }
         }
         if (this.intaveothermode.getSelected().equalsIgnoreCase("IntaveBlant")) {
            this.blockVelocity = true;
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("Legit")) {
         if (this.mc.objectMouseOver.entityHit != null && this.mc.thePlayer.hurtTime == 9 && !this.mc.thePlayer.isBurning()) {
            this.mc.thePlayer.movementInput.jump = true;
            ++this.ticks;
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("Polar")) {
         if (mc.thePlayer.onGround && mc.thePlayer.hurtTime == 9 && mc.currentScreen == null) {
            if (this.jumped > 2) {
               this.jumped = 0;
            } else {
               ++this.jumped;
               if (mc.thePlayer.ticksExisted % 5 != 0) {
                  mc.gameSettings.keyBindJump.pressed = true;
               }
            }
         } else if (mc.thePlayer.hurtTime == 8) {
            mc.gameSettings.keyBindJump.pressed = GameSettings.isKeyDown(mc.gameSettings.keyBindJump);
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("PolarOther")) {
         if (this.polarothermode.getSelected().equalsIgnoreCase("SetXZ")) {
            if(mc.thePlayer.hurtTime >= 1 && mc.thePlayer.hurtTime < 6) {
               double multi = 1.2224324, min = 0.1, max = 0.5;
               if ((Math.abs(mc.thePlayer.getMotion().x) > min && Math.abs(mc.thePlayer.getMotion().z) > min) && (Math.abs(mc.thePlayer.getMotion().x) < max && Math.abs(mc.thePlayer.getMotion().z) < max)) {
                  mc.thePlayer.getMotion().x /= multi;
                  mc.thePlayer.getMotion().z /= multi;
               }
            }
         }
      }
   }

}

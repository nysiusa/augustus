package net.augustus.modules.combat;

import java.awt.Color;

import net.augustus.events.*;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;

public class MoreKB extends Module {
   public StringValue mode = new StringValue(1,"Mode",this,"Legit",new String[]{"Legit","Packet","Sprint"});
   public StringValue leigt_mode = new StringValue(2,"LegtiMode",this,"LegitFast",new String[]{"LegitFast","Legit","LegitPacket"});
   public StringValue sprint_mode = new StringValue(3,"SprintMode",this,"FastSprint",new String[]{"FastSprint", "FastSprintPacket"});
   public StringValue packet_mode = new StringValue(4,"PacketMode",this,"ExtraPacket",new String[]{"ExtraPacket","NoramlPacket","DoublePacket"});

   public DoubleValue legit_LegitFastDelay = new DoubleValue(4,"LegitFastDelay",this,(double)50.0F, (double)0.0F, (double)1000.0F,1);

   public BooleanValue sprint_onlyMove = new BooleanValue(5,"OnlyMovement",this,true);

   private boolean isHit = false;
   private final TimeUtil attackTimer = new TimeUtil();
   private EntityLivingBase target;
   private long d = 0L;

   public MoreKB() {
      super("MoreKB", new Color(252, 73, 3), Categorys.COMBAT);
   }


   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @EventTarget
   public void onWorld(EventWorld eventWorld) {

   }

   @EventTarget
   public void onPreMoiton(EventPreMotion e) {
      if (this.mode.getSelected().equalsIgnoreCase("Legit")) {
         if (this.leigt_mode.getSelected().equalsIgnoreCase("legit")) {
            mc.gameSettings.keyBindSprint.pressed = true;
            if (this.isHit && this.attackTimer.hasReached(this.d / 2L)) {
               this.isHit = false;
               mc.thePlayer.setSprinting(false);
            }
         }
         if (this.leigt_mode.getSelected().equalsIgnoreCase("LegitFast")) {
            if (this.isHit) {
               mc.thePlayer.sprintingTicksLeft = 0;
            }
         }
      }
   }

   @EventTarget
   public void onEventUpdate(EventUpdate eventUpdate) {

   }

   @EventTarget
   public void onEventAttackEntity(EventAttackEntity eventAttackEntity) {
      if (this.mode.getSelected().equalsIgnoreCase("Sprint")) {
         if (this.sprint_mode.getSelected().equalsIgnoreCase("FastSprintPacket")) {
            if (!this.sprint_onlyMove.getBoolean() || MoveUtil.isMoving()) {
               if (mc.thePlayer.isSprinting()) {
                  mc.thePlayer.setSprinting(false);
               }
               mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            }
         }
         if (this.sprint_mode.getSelected().equalsIgnoreCase("FastSprint")) {
            if (!this.sprint_onlyMove.getBoolean() || MoveUtil.isMoving()) {
               if (mc.thePlayer.isSprinting()) {
                  mc.thePlayer.setSprinting(false);
               }
               mc.thePlayer.setServerSprintState(true);
            }
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("Packet")) {
         if (this.packet_mode.getSelected().equalsIgnoreCase("DoublePacket")) {
            mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
            mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
            mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            mc.thePlayer.setServerSprintState(true);
         }
         if (this.packet_mode.getSelected().equalsIgnoreCase("ExtraPacket")) {
            if (mc.thePlayer.isSprinting()) {
               mc.thePlayer.setSprinting(true);
            }
            mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
            mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
            mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            mc.thePlayer.setServerSprintState(true);
         }
         if (this.packet_mode.getSelected().equalsIgnoreCase("NoramlPacket")) {
            if (this.mc.thePlayer.isSprinting()) {
               this.mc.thePlayer.setSprinting(false);
            }

            this.mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(this.mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            this.mc.thePlayer.setSprinting(true);
         }
      }
      if (this.mode.getSelected().equalsIgnoreCase("Legit")) {
         if (this.leigt_mode.getSelected().equalsIgnoreCase("LegitPacket")) {
            if (!this.mc.gameSettings.keyBindForward.pressed || this.mc.thePlayer.isSneaking()) {
               return;
            }

            if (this.mc.thePlayer.isSprinting()) {
               this.mc.thePlayer.setSprinting(false);
               this.mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(this.mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
               this.mc.thePlayer.setServerSprintState(true);
               this.mc.thePlayer.setSprinting(true);
            }
         }
         if (this.leigt_mode.getSelected().equalsIgnoreCase("legitFast")) {
            if (!this.isHit) {
               this.isHit = true;
               this.attackTimer.reset();
               this.d = (long)this.legit_LegitFastDelay.getValue();
            }
         }
      }

   }

   public String getSuffix() {
      return this.mode.getSelected().equals("Sprint") ? this.sprint_mode.getSelected() : this.mode.getSelected();
   }
}
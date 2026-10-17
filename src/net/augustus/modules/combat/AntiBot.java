package net.augustus.modules.combat;

import java.awt.Color;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import net.augustus.events.EventReadPacket;
import net.augustus.events.EventTick;
import net.augustus.events.EventUpdate;
import net.augustus.events.EventWorld;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.*;
import net.minecraft.world.WorldSettings;

public class AntiBot extends Module {
   public static List<EntityPlayer> bots = new ArrayList();
   private BooleanValue checkTab = new BooleanValue(7, "Tab", this, true);
   public BooleanValue livingTime = new BooleanValue(6, "LivingTime", this, true);
   public DoubleValue livingTime_Ticks = new DoubleValue(5, "LivingTicks", this, 40.0, 0.0, 600.0, 0);
   private BooleanValue customNameTag = new BooleanValue(4, "CustomNameTag", this, true);
   private BooleanValue entityID = new BooleanValue(3, "EntityID", this, false);
   private BooleanValue matrix = new BooleanValue(2, "Matrix", this, false);
   public BooleanValue hypixel = new BooleanValue(1,"Hypixel",this,false);
   private static final List<Integer> groundBotList = new ArrayList();
   private static final List<String> playerName = new ArrayList();
   private boolean wasAdded = false;
   private String name;
   private final ArrayList<Integer> removedBots = new ArrayList();
   private final ArrayList<Integer> spawnInCBBots = new ArrayList();

   public AntiBot() {
      super("AntiBot", Color.GREEN, Categorys.COMBAT);
   }

   @EventTarget
   public void onTick(EventTick e) {
      Iterator var3 = this.mc.theWorld.loadedEntityList.iterator();

      while(true) {
         Entity ent;
         do {
            do {
               if (!var3.hasNext()) {
                  return;
               }

               ent = (Entity)var3.next();
            } while(ent == this.mc.thePlayer);
         } while(!(ent instanceof EntityPlayer));

         if (ent.getCustomNameTag() == this.mc.thePlayer.getCustomNameTag() || ent.getCustomNameTag() == this.mc.thePlayer.getName()) {
            this.mc.theWorld.removeEntity(ent);
         }

         if (ent.getCustomNameTag() == "" && this.matrix.getBoolean()) {
            this.mc.theWorld.removeEntity(ent);
         }

         if (ent.isInvisible() && this.hypixel.getBoolean()) {
            this.mc.theWorld.removeEntity(ent);
         }
      }
   }

   @EventTarget
   public void onWorld(EventWorld eventWorld) {
      this.clearAll();
   }

   public void onEnable() {
      super.onEnable();
      this.clearAll();
      this.wasAdded = false;
   }

   public void onDisable() {
      super.onDisable();
      this.clearAll();
      this.wasAdded = false;
   }

   private void clearAll() {
      playerName.clear();
      bots.clear();
      this.wasAdded = false;
      this.removedBots.clear();
      this.spawnInCBBots.clear();
      this.name = "";
   }

   @EventTarget
   public void onRecv(EventReadPacket event) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         Packet packet;
         if (this.matrix.getBoolean()) {
            packet = event.getPacket();
            if (packet instanceof S41PacketServerDifficulty) {
               this.wasAdded = false;
            }

            if (packet instanceof S38PacketPlayerListItem) {
               S38PacketPlayerListItem packetListItem = (S38PacketPlayerListItem)packet;
               S38PacketPlayerListItem.AddPlayerData data = (S38PacketPlayerListItem.AddPlayerData)packetListItem.getPlayers().get(0);
               if (data.getProfile() != null && data.getProfile().getName() != null) {
                  this.name = data.getProfile().getName();
                  if (!this.wasAdded) {
                     this.wasAdded = this.name.equals(mc.thePlayer.getCommandSenderEntity().getName());
                  } else if (!mc.thePlayer.isSpectator() && !mc.thePlayer.capabilities.allowFlying && data.getPing() != 0 && data.getGameMode() != WorldSettings.GameType.NOT_SET) {
                     event.setCanceled(true);
                  }
               }
            }
         }

         packet = event.getPacket();
         Entity entity;


         if (packet instanceof S0CPacketSpawnPlayer) {
            if (KillAura.target != null && !this.removedBots.contains(((S0CPacketSpawnPlayer)packet).getEntityID())) {
               this.spawnInCBBots.add(((S0CPacketSpawnPlayer)packet).getEntityID());
            }
         } else if (packet instanceof S13PacketDestroyEntities) {
            Collection<? extends Integer> collection = (Collection) Arrays.stream(((S13PacketDestroyEntities)packet).getEntityIDs()).boxed().collect(Collectors.toCollection(ArrayList::new));
            this.removedBots.addAll(collection);
         }

      }
   }

   @EventTarget
   public void onEventTick(EventTick eventTick) {
      List<EntityPlayer> tab = getTabPlayerList();
      Iterator var3;
      Entity entity;
      if (mc.thePlayer.ticksExisted > 110) {
         var3 = mc.theWorld.loadedEntityList.iterator();

         while(var3.hasNext()) {
            entity = (Entity)var3.next();
            if (this.customNameTag.getBoolean() && entity instanceof EntityPlayer && entity != mc.thePlayer && Objects.equals(entity.getCustomNameTag(), "") && !bots.contains((EntityPlayer)entity)) {
               bots.add((EntityPlayer)entity);
            }
         }
      }

      var3 = mc.theWorld.loadedEntityList.iterator();

      while(var3.hasNext()) {
         entity = (Entity)var3.next();
         if (entity instanceof EntityPlayer) {
            if (this.checkTab.getBoolean() && !tab.contains(entity)) {
               bots.add((EntityPlayer)entity);
            }

            if (this.livingTime.getBoolean() && (double)entity.ticksExisted < this.livingTime_Ticks.getValue() && entity != mc.thePlayer && !bots.contains(entity)) {
               bots.add((EntityPlayer)entity);
            }
         }
      }

   }



   public static List<EntityPlayer> getTabPlayerList() {
      NetHandlerPlayClient var4 = Minecraft.getMinecraft().thePlayer.sendQueue;
      List<EntityPlayer> list = new ArrayList();
      List<NetworkPlayerInfo> players = GuiPlayerTabOverlay.field_175252_a.sortedCopy(var4.getPlayerInfoMap());
      Iterator var3 = players.iterator();

      while(var3.hasNext()) {
         NetworkPlayerInfo o = (NetworkPlayerInfo)var3.next();
         NetworkPlayerInfo info = o;
         if (info != null) {
            list.add(Minecraft.getMinecraft().theWorld.getPlayerEntityByName(info.getGameProfile().getName()));
         }
      }

      return list;
   }

   public static boolean isServerBot(Entity entity) {
      if (mm.antiBot.isToggled() && entity instanceof EntityPlayer) {
         if (bots.contains(entity)) {
            return true;
         } else if (!Boolean.valueOf(mm.antiBot.entityID.getBoolean()) || entity.getEntityId() < 1000000000 && entity.getEntityId() > -1) {
            return true;
         }
      }
         return false;
   }
}

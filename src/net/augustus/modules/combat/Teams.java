package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;

import net.augustus.events.EventTick;
import net.augustus.events.EventWorld;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.LogUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.scoreboard.ScorePlayerTeam;

public class Teams extends Module {
   public BooleanValue scoreBoard = new BooleanValue(1, "ScoreBoard", this, false);
   public BooleanValue nameColor = new BooleanValue(2, "NameColor", this, true);
   public BooleanValue armorColor = new BooleanValue(3, "ArmorColor", this, true);
   public BooleanValue gommeSW = new BooleanValue(4, "GommeSE", this, false);
   public BooleanValue clrOnWorld = new BooleanValue(5, "ClearOnWorld", this, false);
   public BooleanValue listTeammates = new BooleanValue(6, "ListTeammates", this, false);
   private ArrayList<EntityPlayer> teamMates = new ArrayList();

   public Teams() {
      super("Teams", Color.red, Categorys.COMBAT);
   }

   @EventTarget
   public void onEventTick(EventTick eventTick) {
      if (mc != null && mc.theWorld != null && mc.thePlayer != null) {
         this.teamMates = new ArrayList();
         Iterator var2 = mc.theWorld.loadedEntityList.iterator();

         while(var2.hasNext()) {
            Entity entity = (Entity)var2.next();
            if (entity instanceof EntityPlayer) {
               if (this.isInYourTeam(entity)) {
                  this.teamMates.add((EntityPlayer)entity);
               } else if (this.teamMates.contains(entity)) {
                  this.teamMates.remove(entity);
               }
            }
         }
      }
   }

   @EventTarget
   public void onWorld(EventWorld eventWorld) {
      if (this.clrOnWorld.getBoolean()) {
         this.teamMates.clear();
      }

      this.listTeammates.setBoolean(false);
   }

   public void onEnable() {
      this.listTeammates.setBoolean(false);
      this.teamMates.clear();
   }

   public void onDisable() {
      this.teamMates.clear();
      this.listTeammates.setBoolean(false);
   }

   public boolean isInYourTeam(Entity entity) {
      if (mc.thePlayer != null && mc.theWorld != null && entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (this.scoreBoard.getBoolean() && mc.thePlayer.getTeam() != null && player.getTeam() != null && mc.thePlayer.getTeam().isSameTeam(player.getTeam())) {
            return true;
         } else {
            String displayName = mc.thePlayer.getDisplayName().getFormattedText();
            String targetName;
            String clientName;
            if (this.gommeSW.getBoolean() && displayName != null && player.getDisplayName() != null) {
               targetName = player.getDisplayName().getFormattedText().replace("§r", "");
               clientName = displayName.replace("§r", "");
               if (targetName.startsWith("T") && clientName.startsWith("T") && targetName.length() > 1 && clientName.length() > 1 && Character.isDigit(targetName.charAt(1)) && Character.isDigit(clientName.charAt(1))) {
                  return targetName.charAt(1) == clientName.charAt(1);
               }
            }

            if (this.nameColor.getBoolean() && displayName != null && player.getDisplayName() != null) {
               targetName = player.getDisplayName().getFormattedText().replace("§r", "");
               clientName = displayName.replace("§r", "");
               return targetName.startsWith("§" + clientName.charAt(1));
            } else {
               if (this.armorColor.getBoolean()) {
                  for(int i = 0; i < 4; ++i) {
                     if (mc.thePlayer.getCurrentArmor(i) != null && player.getCurrentArmor(i) != null) {
                        ItemArmor playerItem = (ItemArmor)mc.thePlayer.getCurrentArmor(i).getItem();
                        ItemArmor entityItem = (ItemArmor)player.getCurrentArmor(i).getItem();
                        if (playerItem.getColor(mc.thePlayer.getCurrentArmor(i)) == entityItem.getColor(player.getCurrentArmor(i)) && entityItem.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) {
                           return true;
                        }
                     }
                  }
               }

               return false;
            }
         }
      } else {
         return false;
      }
   }

   public ArrayList<EntityPlayer> getTeamMates() {
      return this.teamMates;
   }

   public void setTeamMates(ArrayList<EntityPlayer> teamMates) {
      this.teamMates = teamMates;
   }
}

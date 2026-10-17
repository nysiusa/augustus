package net.augustus.modules.player;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

import net.augustus.events.*;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.RandomUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.TimeUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import org.lwjgl.input.Mouse;

public class ChestStealer extends Module {
   public final StringValue timing = new StringValue(488, "Steal Item Timing", this, "Update", new String[]{"Tick", "Update", "EarlyTick", "LateTick", "Move"});
   private final BooleanValue pre = new BooleanValue(13347, "PreStealer", this, true);
   public final BooleanValue post = new BooleanValue(7794, "PostStealer", this, false);
   private final BooleanValue chest = new BooleanValue(15509, "Chest", this, true);
   public static final net.augustus.utils.skid.xylitol.TimeUtil timer = new net.augustus.utils.skid.xylitol.TimeUtil();
   private final BooleanValue furnace = new BooleanValue(10216, "Furnace", this, true);
   private final BooleanValue brewingStand = new BooleanValue(15818, "BrewingStand", this, true);
   public static net.augustus.utils.skid.xylitol.TimeUtil openChestTimer = new net.augustus.utils.skid.xylitol.TimeUtil();
   public final DoubleValue openDelay = new DoubleValue(488, "StartDelay", this, 100.0, 0.0, 1000.0, 0);
   private final DoubleValue delay = new DoubleValue(3957, "StealDelay", this, 100.0, 0.0, 300.0, 0);
   public final BooleanValue smart = new BooleanValue(168, "SmartStealer", this, true);
   public final BooleanValue random = new BooleanValue(141, "RandomStealer", this, false);
   public final BooleanValue autoClose = new BooleanValue(142, "AutoCloseChest", this, true);
   public final StringValue stealMode = new StringValue(117, "Steal Item Mode", this, "Packet", new String[]{"Normal", "Packet", "RealMouse", "InstantExploit"});
   public final BooleanValue disabled = new BooleanValue(118, "DisabledOnWorld", this, true);

   @EventTarget
   public void onWorld(EventWorld eventWorld) {
      if (this.disabled.getBoolean()) {
         this.setToggled(false);
      }

   }

   public ChestStealer() {
      super("ChestStealer", new Color(-1), Categorys.PLAYER);

   }

   public void onEnable() {
      timer.reset();
      openChestTimer.reset();
   }

   public void onDisable() {
      timer.reset();
      openChestTimer.reset();
   }

   @EventTarget
   public void onEventUpdate(EventUpdate eventUpdate) {
      if (this.timing.getSelected().equals("Update")) {
         if (mc.currentScreen == null) {
            timer.reset();
            openChestTimer.reset();
         } else {
            GuiScreen screen = mc.currentScreen;
            if (screen instanceof GuiChest && this.chest.getBoolean() || screen instanceof GuiFurnace && this.furnace.getBoolean() || screen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
               if (!openChestTimer.hasReached(this.openDelay.getValue())) {
                  return;
               }

               ArrayList itemPos;
               int i;
               ItemStack itemStack;
               Integer integer;
               boolean b;
               Iterator var11;
               if (screen instanceof GuiChest) {
                  GuiChest chest = (GuiChest)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiFurnace) {
                  GuiFurnace chest = (GuiFurnace)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiBrewingStand) {
                  GuiBrewingStand chest = (GuiBrewingStand)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               }
            }

         }
      }
   }

   @EventTarget
   public void onEventTick(EventTick eventTick) {
      if (this.timing.getSelected().equals("Tick")) {
         if (mc.currentScreen == null) {
            timer.reset();
            openChestTimer.reset();
         } else {
            GuiScreen screen = mc.currentScreen;
            if (screen instanceof GuiChest && this.chest.getBoolean() || screen instanceof GuiFurnace && this.furnace.getBoolean() || screen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
               if (!openChestTimer.hasReached(this.openDelay.getValue())) {
                  return;
               }

               ArrayList itemPos;
               int i;
               ItemStack itemStack;
               Integer integer;
               boolean b;
               Iterator var11;
               if (screen instanceof GuiChest) {
                  GuiChest chest = (GuiChest)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiFurnace) {
                  GuiFurnace chest = (GuiFurnace)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiBrewingStand) {
                  GuiBrewingStand chest = (GuiBrewingStand)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               }
            }

         }
      }
   }

   @EventTarget
   public void onEventMove(EventMove eventMove) {
      if (this.timing.getSelected().equals("Move")) {
         if (mc.currentScreen == null) {
            timer.reset();
            openChestTimer.reset();
         } else {
            GuiScreen screen = mc.currentScreen;
            if (screen instanceof GuiChest && this.chest.getBoolean() || screen instanceof GuiFurnace && this.furnace.getBoolean() || screen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
               if (!openChestTimer.hasReached(this.openDelay.getValue())) {
                  return;
               }

               ArrayList itemPos;
               int i;
               ItemStack itemStack;
               Integer integer;
               boolean b;
               Iterator var11;
               if (screen instanceof GuiChest) {
                  GuiChest chest = (GuiChest)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiFurnace) {
                  GuiFurnace chest = (GuiFurnace)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiBrewingStand) {
                  GuiBrewingStand chest = (GuiBrewingStand)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               }
            }

         }
      }
   }

   @EventTarget
   public void onEventEarlyTick(EventEarlyTick eventEarlyTick) {
      if (this.timing.getSelected().equals("EarlyTick")) {
         if (mc.currentScreen == null) {
            timer.reset();
            openChestTimer.reset();
         } else {
            GuiScreen screen = mc.currentScreen;
            if (screen instanceof GuiChest && this.chest.getBoolean() || screen instanceof GuiFurnace && this.furnace.getBoolean() || screen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
               if (!openChestTimer.hasReached(this.openDelay.getValue())) {
                  return;
               }

               ArrayList itemPos;
               int i;
               ItemStack itemStack;
               Integer integer;
               boolean b;
               Iterator var11;
               if (screen instanceof GuiChest) {
                  GuiChest chest = (GuiChest)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiFurnace) {
                  GuiFurnace chest = (GuiFurnace)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               } else if (screen instanceof GuiBrewingStand) {
                  GuiBrewingStand chest = (GuiBrewingStand)screen;
                  itemPos = new ArrayList();

                  for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                     itemStack = chest.inventorySlots.getSlot(i).getStack();
                     if (itemStack != null) {
                        if (this.smart.getBoolean()) {
                           if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                              itemPos.add(i);
                           }
                        } else {
                           itemPos.add(i);
                        }
                     }
                  }

                  if (this.random.getBoolean()) {
                     Collections.shuffle(itemPos);
                  }

                  if (timer.hasReached((double)((long)this.delay.getValue()))) {
                     b = false;
                     var11 = itemPos.iterator();

                     while(var11.hasNext()) {
                        integer = (Integer)var11.next();
                        this.stealItem(integer);
                        b = true;
                        if (this.delay.getValue() != 0.0) {
                           break;
                        }
                     }

                     if (!b && this.autoClose.getBoolean()) {
                        openChestTimer.reset();
                        mc.thePlayer.closeScreen();
                     }
                  }
               }
            }

         }
      }
   }

   @EventTarget
   public void onEventLateTick(EventLateTick eventLateTick) {
      if (mc.currentScreen == null) {
         timer.reset();
         openChestTimer.reset();
      } else {
         GuiScreen screen = mc.currentScreen;
         if (screen instanceof GuiChest && this.chest.getBoolean() || screen instanceof GuiFurnace && this.furnace.getBoolean() || screen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
            if (!openChestTimer.hasReached(this.openDelay.getValue())) {
               return;
            }

            ArrayList itemPos;
            int i;
            ItemStack itemStack;
            Integer integer;
            boolean b;
            Iterator var11;
            if (screen instanceof GuiChest) {
               GuiChest chest = (GuiChest)screen;
               itemPos = new ArrayList();

               for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                  itemStack = chest.inventorySlots.getSlot(i).getStack();
                  if (itemStack != null) {
                     if (this.smart.getBoolean()) {
                        if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                           itemPos.add(i);
                        }
                     } else {
                        itemPos.add(i);
                     }
                  }
               }

               if (this.random.getBoolean()) {
                  Collections.shuffle(itemPos);
               }

               if (timer.hasReached((double)((long)this.delay.getValue()))) {
                  b = false;
                  var11 = itemPos.iterator();

                  while(var11.hasNext()) {
                     integer = (Integer)var11.next();
                     this.stealItem(integer);
                     b = true;
                     if (this.delay.getValue() != 0.0) {
                        break;
                     }
                  }

                  if (!b && this.autoClose.getBoolean()) {
                     openChestTimer.reset();
                     mc.thePlayer.closeScreen();
                  }
               }
            } else if (screen instanceof GuiFurnace) {
               GuiFurnace chest = (GuiFurnace)screen;
               itemPos = new ArrayList();

               for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                  itemStack = chest.inventorySlots.getSlot(i).getStack();
                  if (itemStack != null) {
                     if (this.smart.getBoolean()) {
                        if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                           itemPos.add(i);
                        }
                     } else {
                        itemPos.add(i);
                     }
                  }
               }

               if (this.random.getBoolean()) {
                  Collections.shuffle(itemPos);
               }

               if (timer.hasReached((double)((long)this.delay.getValue()))) {
                  b = false;
                  var11 = itemPos.iterator();

                  while(var11.hasNext()) {
                     integer = (Integer)var11.next();
                     this.stealItem(integer);
                     b = true;
                     if (this.delay.getValue() != 0.0) {
                        break;
                     }
                  }

                  if (!b && this.autoClose.getBoolean()) {
                     openChestTimer.reset();
                     mc.thePlayer.closeScreen();
                  }
               }
            } else if (screen instanceof GuiBrewingStand) {
               GuiBrewingStand chest = (GuiBrewingStand)screen;
               itemPos = new ArrayList();

               for(i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
                  itemStack = chest.inventorySlots.getSlot(i).getStack();
                  if (itemStack != null) {
                     if (this.smart.getBoolean()) {
                        if (this.isBestChestItem(itemStack) && this.isBestItem(itemStack)) {
                           itemPos.add(i);
                        }
                     } else {
                        itemPos.add(i);
                     }
                  }
               }

               if (this.random.getBoolean()) {
                  Collections.shuffle(itemPos);
               }

               if (timer.hasReached((double)((long)this.delay.getValue()))) {
                  b = false;
                  var11 = itemPos.iterator();

                  while(var11.hasNext()) {
                     integer = (Integer)var11.next();
                     this.stealItem(integer);
                     b = true;
                     if (this.delay.getValue() != 0.0) {
                        break;
                     }
                  }

                  if (!b && this.autoClose.getBoolean()) {
                     openChestTimer.reset();
                     mc.thePlayer.closeScreen();
                  }
               }
            }
         }

      }
   }

   private void stealItem(int slot) {
      Slot slot1;
      IOException var5;
      if (mc.currentScreen instanceof GuiChest && this.chest.getBoolean()) {
         GuiChest chest = (GuiChest)mc.currentScreen;
         slot1 = chest.inventorySlots.getSlot(slot);
         if (this.stealMode.getSelected().equals("Normal")) {
            try {
               chest.forceShift = true;
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var10) {
               var5 = var10;
               var5.printStackTrace();
            }
         } else if (this.stealMode.getSelected().equals("Packet")) {
            mc.playerController.windowClick(chest.inventorySlots.windowId, slot, 0, 1, mc.thePlayer);
         } else if (this.stealMode.getSelected().equalsIgnoreCase("RealMouse")) {
            try {
               if (Mouse.isGrabbed()) {
                  Mouse.setGrabbed(false);
               }

               chest.forceShift = true;
               Mouse.setCursorPosition(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop);
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var9) {
               var5 = var9;
               var5.printStackTrace();
            }
         } else if (slot1 != null && slot1.getHasStack()) {
            mc.getNetHandler().addToSendQueue(new C0EPacketClickWindow(chest.inventorySlots.windowId, slot, 0, 1, slot1.getStack(), (short)1));
         }

         timer.reset();
      } else if (mc.currentScreen instanceof GuiFurnace && this.furnace.getBoolean()) {
         GuiFurnace chest = (GuiFurnace)mc.currentScreen;
         slot1 = chest.inventorySlots.getSlot(slot);
         if (this.stealMode.getSelected().equals("Normal")) {
            try {
               chest.forceShift = true;
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var8) {
               var5 = var8;
               var5.printStackTrace();
            }
         } else if (this.stealMode.getSelected().equals("Packet")) {
            mc.playerController.windowClick(chest.inventorySlots.windowId, slot, 0, 1, mc.thePlayer);
         } else {
            try {
               if (Mouse.isGrabbed()) {
                  Mouse.setGrabbed(false);
               }

               chest.forceShift = true;
               Mouse.setCursorPosition(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop);
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var7) {
               var5 = var7;
               var5.printStackTrace();
            }
         }

         timer.reset();
      } else if (mc.currentScreen instanceof GuiBrewingStand && this.brewingStand.getBoolean()) {
         GuiBrewingStand chest = (GuiBrewingStand)mc.currentScreen;
         slot1 = chest.inventorySlots.getSlot(slot);
         if (this.stealMode.getSelected().equals("Normal")) {
            try {
               chest.forceShift = true;
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var6) {
               var5 = var6;
               var5.printStackTrace();
            }
         } else if (this.stealMode.getSelected().equals("Packet")) {
            mc.playerController.windowClick(chest.inventorySlots.windowId, slot, 0, 1, mc.thePlayer);
         } else {
            try {
               if (Mouse.isGrabbed()) {
                  Mouse.setGrabbed(false);
               }

               chest.forceShift = true;
               Mouse.setCursorPosition(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop);
               chest.mouseClicked(slot1.xDisplayPosition + 2 + chest.guiLeft, slot1.yDisplayPosition + 2 + chest.guiTop, 0);
            } catch (IOException var6) {
               var6 = var6;
               var6.printStackTrace();
            }
         }

         timer.reset();
      }

   }

   public boolean isBestChestItem(ItemStack itemStack) {
      if (itemStack.getItem() instanceof ItemSword || itemStack.getItem() instanceof ItemBow || itemStack.getItem() instanceof ItemArmor || itemStack.getItem() instanceof ItemAxe || itemStack.getItem() instanceof ItemPickaxe || itemStack.getItem() instanceof ItemSpade || itemStack.getItem() instanceof ItemFishingRod) {
         ItemStack bestItem = null;
         GuiChest chest = (GuiChest)mc.currentScreen;

         for(int i = 0; i < chest.inventorySlots.inventorySlots.size() - 36; ++i) {
            ItemStack chestItem = chest.inventorySlots.getSlot(i).getStack();
            if (chestItem != null) {
               if (itemStack.getItem() instanceof ItemSword && chestItem.getItem() instanceof ItemSword) {
                  if (this.getDamageSword(itemStack) < this.getDamageSword(chestItem)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemBow && chestItem.getItem() instanceof ItemBow) {
                  if (this.getDamageBow(itemStack) < this.getDamageBow(chestItem)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemArmor && chestItem.getItem() instanceof ItemArmor) {
                  if (((ItemArmor)itemStack.getItem()).armorType == ((ItemArmor)chestItem.getItem()).armorType && this.getDamageReduceAmount(itemStack) < this.getDamageReduceAmount(chestItem)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemFishingRod && chestItem.getItem() instanceof ItemFishingRod) {
                  if (this.getBestRod(itemStack) < this.getBestRod(chestItem)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemTool && chestItem.getItem() instanceof ItemTool && this.getToolSpeed(itemStack) < this.getToolSpeed(chestItem)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public boolean isBestItem(ItemStack itemStack) {
      if (itemStack.getItem() instanceof ItemSword || itemStack.getItem() instanceof ItemBow || itemStack.getItem() instanceof ItemArmor || itemStack.getItem() instanceof ItemAxe || itemStack.getItem() instanceof ItemPickaxe || itemStack.getItem() instanceof ItemSpade || itemStack.getItem() instanceof ItemFishingRod) {
         for(int i = 0; i < mc.thePlayer.inventoryContainer.inventorySlots.size(); ++i) {
            ItemStack inventoryStack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (inventoryStack != null) {
               if (itemStack.getItem() instanceof ItemSword && inventoryStack.getItem() instanceof ItemSword) {
                  if (this.getDamageSword(itemStack) <= this.getDamageSword(inventoryStack)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemBow && inventoryStack.getItem() instanceof ItemBow) {
                  if (this.getDamageBow(itemStack) <= this.getDamageBow(inventoryStack)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemArmor && inventoryStack.getItem() instanceof ItemArmor) {
                  if (((ItemArmor)itemStack.getItem()).armorType == ((ItemArmor)inventoryStack.getItem()).armorType && this.getDamageReduceAmount(itemStack) <= this.getDamageReduceAmount(inventoryStack)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemFishingRod && inventoryStack.getItem() instanceof ItemFishingRod) {
                  if (this.getBestRod(itemStack) <= this.getBestRod(inventoryStack)) {
                     return false;
                  }
               } else if (itemStack.getItem() instanceof ItemTool && inventoryStack.getItem() instanceof ItemTool && this.getToolSpeed(itemStack) <= this.getToolSpeed(inventoryStack)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private double getDamageSword(ItemStack itemStack) {
      double damage = 0.0;
      if (itemStack.getItem() instanceof ItemSword) {
         damage += (double)(((ItemSword)itemStack.getItem()).getAttackDamage() + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, itemStack) * 1.25F);
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damage -= (double)itemStack.getItemDamage() / 10000.0;
      }

      return damage;
   }

   private double getDamageBow(ItemStack itemStack) {
      double damage = 0.0;
      if (itemStack.getItem() instanceof ItemBow) {
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, itemStack) / 8.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, itemStack) / 8.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damage -= (double)itemStack.getItemDamage() / 10000.0;
      }

      return damage;
   }

   private double getToolSpeed(ItemStack itemStack) {
      double damage = 0.0;
      if (itemStack.getItem() instanceof ItemTool) {
         if (itemStack.getItem() instanceof ItemAxe) {
            damage += (double)(itemStack.getItem().getStrVsBlock(itemStack, new Block(Material.wood, MapColor.woodColor)) + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack));
         } else if (itemStack.getItem() instanceof ItemPickaxe) {
            damage += (double)(itemStack.getItem().getStrVsBlock(itemStack, new Block(Material.rock, MapColor.stoneColor)) + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack));
         } else if (itemStack.getItem() instanceof ItemSpade) {
            damage += (double)(itemStack.getItem().getStrVsBlock(itemStack, new Block(Material.sand, MapColor.sandColor)) + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack));
         }

         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, itemStack) / 33.0;
         damage -= (double)itemStack.getItemDamage() / 10000.0;
      }

      return damage;
   }

   private double getDamageReduceAmount(ItemStack itemStack) {
      double damageReduceAmount = 0.0;
      if (itemStack.getItem() instanceof ItemArmor) {
         damageReduceAmount += (double)((float)((ItemArmor)itemStack.getItem()).damageReduceAmount + (float)(6 + EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack) * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack)) / 3.0F);
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.featherFalling.effectId, itemStack) / 11.0;
         if (((ItemArmor)itemStack.getItem()).armorType == 0 && ((ItemArmor)itemStack.getItem()).getArmorMaterial() == ItemArmor.ArmorMaterial.GOLD) {
            damageReduceAmount -= 0.01;
         }

         damageReduceAmount -= (double)itemStack.getItemDamage() / 10000.0;
      }

      return damageReduceAmount;
   }

   private double getBestRod(ItemStack itemStack) {
      double damage = 0.0;
      if (itemStack.getItem() instanceof ItemFishingRod) {
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.lure.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damage += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.luckOfTheSea.effectId, itemStack) / 33.0;
         damage -= (double)itemStack.getItemDamage() / 10000.0;
      }

      return damage;
   }
}

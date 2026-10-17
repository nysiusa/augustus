package net.augustus.modules.combat;

import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import net.augustus.events.*;
import net.augustus.utils.*;
import net.augustus.utils.skid.gothaj.Timer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import me.jDev.xenza.files.FileManager;
import net.augustus.Augustus;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.MidClick;
import net.augustus.notify.GeneralNotifyManager;
import net.augustus.notify.NotificationType;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.BooleansSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.Setting;
import net.augustus.settings.StringValue;
import net.augustus.utils.skid.rise6.BadPacket;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class KillAura extends Module {
   public static boolean ssBlocking;
   private final transient TimeHelper targetDelayTimer = new TimeHelper();
   private final TimeHelper hitTimeHelper = new TimeHelper();
   private final TimeHelper hittedTimeHelper = new TimeHelper();
   private final TimeHelper smartHitTimeHelper = new TimeHelper();
   private final TimeHelper spikesDelayTimeHelper = new TimeHelper();
   private final TimeHelper spikesDurationTimeHelper = new TimeHelper();
   private final TimeHelper dropsDelayTimeHelper = new TimeHelper();
   private final TimeHelper dropsDurationTimeHelper = new TimeHelper();

   public double randomCPS;
   public int attackTimes;
   public Timer clickTimer = new Timer();
   public Timer cpsRandomizationTimer = new Timer();

   private final ArrayList<double[]> positions = new ArrayList<>();
   public static EntityLivingBase target = null;
   public float[] rots = new float[2];
   public float[] lastRots = new float[2];
   public RotationUtil rotationUtil;

   public double range = 3.0;
   public DoubleValue preRange;
   public DoubleValue rangeSetting;
   public DoubleValue targetDelay;
   public DoubleValue yawSpeedMin;
   public DoubleValue yawSpeedMax;
   public DoubleValue pitchSpeedMin;
   public DoubleValue pitchSpeedMax;
   public StringValue clickMode;
   public DoubleValue minDelay;
   public DoubleValue maxDelay;
   public DoubleValue minCPS;
   public DoubleValue maxCPS;
   public DoubleValue minRandomOff;
   public DoubleValue maxRandomOff;
   public DoubleValue minRandomCps;
   public DoubleValue maxRandomCps;
   public DoubleValue GFunction;
   public DoubleValue minGFuctionCps;
   public DoubleValue maxGFuctionCps;
   public DoubleValue minHurtTimeCps;
   public DoubleValue maxHurtTimeCps;
   public DoubleValue better_minNoramlcps;
   public DoubleValue better_maxNoramlcps;
   public DoubleValue better_maxReducecps;
   public DoubleValue better_minReducecps;
   public BooleanValue gommeFix;
   public BooleanValue grimfunni;
   public BooleanValue onlyAim;
   public BooleanValue nonSilentRotation;
   public BooleanValue rayTrace;
   public BooleanValue betterHit;


   public DoubleValue hitChance;
   public DoubleValue randomStrength;
   public BooleanValue player;
   public BooleanValue mob;
   public BooleanValue animal;
   public BooleanValue villager;
   public BooleanValue armorStand;
   public BooleanValue invisible;
   public BooleanValue interpolation;
   public BooleanValue smoothBackRotate;
   public BooleanValue stopOnTarget;
   public BooleanValue testhit;
   public BooleanValue clickMouse;
   public BooleanValue smarthitv2;
   public StringValue smarthitMode;
   public BooleanValue autoResetTick;
   public BooleanValue resetTimer;
   public DoubleValue resetDuration; //idk if its duration or something else lol
   public BooleanValue legitPolarClick;

   public BooleanValue advancedClicking;
   public DoubleValue cpsCAP;
   public DoubleValue cpsCAPRMin;
   public DoubleValue cpsCAPRMax;
   public BooleanValue spikes;
   public DoubleValue spikesDelayMin;
   public DoubleValue spikesDelayMax;
   public DoubleValue spikesDurationMin;
   public DoubleValue spikesDurationMax;
   public DoubleValue minSCPS;
   public DoubleValue maxSCPS;
   public BooleanValue drops;
   public DoubleValue dropsDelayMin;
   public DoubleValue dropsDelayMax;
   public DoubleValue dropsDurationMin;
   public DoubleValue dropsDurationMax;
   public DoubleValue minDCPS;
   public DoubleValue maxDCPS;

   public BooleanValue perfectHit;
   public BooleanValue perfectHitGomme;
   public BooleanValue moveFix;
   public BooleanValue silentMoveFix;
   public BooleanValue bestHitVec;
   public BooleanValue smartAim;
   public BooleanValue throughWalls;
   public BooleanValue slowDown;
   public BooleanValue coolDown;
   public BooleanValue preHit;
   public BooleanValue inInv;
   public BooleanValue randomize;
   public BooleanValue block;
   public BooleanValue multi;
   public BooleanValue heuristics;
   public BooleanValue hazeRange;
   public DoubleValue hazeAdd;
   public DoubleValue hazeMax;
   public BooleanValue intave;
   public BooleanValue advancedRots;
   public StringValue mode;
   public StringValue movefixMode;
   public BooleansSetting targets;
   public StringValue sortMode;
   public StringValue targetRandom;
   public StringValue rangeMode;
   public StringValue attackMode;
   public StringValue blockMode;
   public StringValue attackMode2;

   //smart block
   public BooleanValue smartBlock;
   public BooleanValue healthLower = new BooleanValue(5348, "HealthLower", this, false);
   public BooleanValue otherBlocking = new BooleanValue(534895, "OtherBlocking", this, false);
   public BooleanValue gearDiff = new BooleanValue(4385654, "GearDiff", this, false);
   public BooleanValue health = new BooleanValue(1472389, "Health", this, false);
   public BooleanValue rangeBlock = new BooleanValue(8494326, "Range", this, false);
   public BooleansSetting blockConditions;
   public DoubleValue blockHealth;
   public DoubleValue rangeBlockValue;


   public DoubleValue startBlock;
   public DoubleValue endBlock;
   public DoubleValue endBlockHitOnly;
   public BooleanValue unblockHit;
   public BooleanValue unblockHitOnly;
   public StringValue targetMark;
   public DoubleValue interpolation_YawMin;
   public DoubleValue interpolation_YawMax;
   public DoubleValue interpolation_PitchMin;
   public DoubleValue interpolation_PitchMax;
   public DoubleValue interp_heu_Min;
   public DoubleValue interp_heu_Max;
   public DoubleValue boxSize;

   public boolean smmothRotateFlag = false;
   //end of settings

   public boolean backRotate = false;
   private final int multiClickCounter = 0;
   private long time = 50L;
   private EntityLivingBase lastTarget = null;
   private long randomDelay = 100L;
   private Vec3 best;
   private Object[] recordedClicks;
   private final int counter = 0;
   private long lastTime;
   public int tick = 0;
   private static int clicked;
   private static int clicked2;
   public long nextSpikeDelay = 0, spikeDuration = 0;
   public long nextDropDelay = 0, dropDuration = 0;
   public boolean spikeCPS = false, dropCPS = false;

   public KillAura() {
      super("KillAura", new Color(102, 38, 28, 255), Categorys.COMBAT);

      preRange = new DoubleValue(1, "AimTargetRange", this, 4.0, 0.0, 15.0, 1);
      rangeSetting = new DoubleValue(2, "AttackRange", this, 3.0, 3.0, 6.0, 2);
      targetDelay = new DoubleValue(3, "TargetDelay", this, 500.0, 0.0, 1000.0, 0);
      yawSpeedMin = new DoubleValue(64, "YawMoveSpeedMin", this, 40.0, 1.0, 180.0, 0);
      yawSpeedMax = new DoubleValue(4, "YawMoveSpeedMax", this, 40.0, 1.0, 180.0, 0);
      pitchSpeedMin = new DoubleValue(65, "PitchMoveSpeedMin", this, 40.0, 1.0, 180.0, 0);
      pitchSpeedMax = new DoubleValue(5, "PitchMoveSpeedMax", this, 40.0, 1.0, 180.0, 0);
      //Click
      clickMode = new StringValue(7,"ClickMode",this,"Noraml",new String[]{"Noraml","Advanced","Delay","HurtTime","LegitJitter","LegitSimulateClick","Function","GaussianFunction"});
      //Noraml Attack
      minCPS = new DoubleValue(6, "MinCPS", this, 10.0, 0.0, 40.0, 0);
      maxCPS = new DoubleValue(46445, "MaxCPS", this, 12.0, 0.0, 40.0, 0);
      //Delay Attack
      minDelay = new DoubleValue(8,"MinAttackDelay",this,40,1,1000,0);
      maxDelay = new DoubleValue(9,"MaxAttackDelay",this,40,1,1000,0);
      //Function Attack
      minRandomCps = new DoubleValue(10,"MinFunctionCps",this,1,0,40,0);
      maxRandomCps = new DoubleValue(11,"MaxFunctionCps",this,1,0,40,0);
      minRandomOff = new DoubleValue(12,"MinFunctionSizeOff",this,0.0f,0.0f,1.2f,1);
      maxRandomOff = new DoubleValue(13,"MaxFunctionSizeOff",this,0.0f,0.0f,1.2f,1);
      //GaussianFunction Attack
      GFunction = new DoubleValue(14,"GaussisanFuctionValue",this,4.0f, 0.0f, 6.0f,1);
      minGFuctionCps = new DoubleValue(15,"MinGFuctionCps",this,5,1,25,0);
      maxGFuctionCps = new DoubleValue(16,"MaxGFuctionCps",this,10,1,25,0);
      //HurtTime Attack
      maxHurtTimeCps = new DoubleValue(17,"MaxHurtTimeCps",this,10,1,30,0);
      minHurtTimeCps = new DoubleValue(18,"MinHurtTimeCps",this,10,1,30,0);
      //Advanced Click
      better_minNoramlcps = new DoubleValue(19,"MinNoramlCps",this,10,1,40,0);
      better_maxNoramlcps = new DoubleValue(20,"MaxNoramlCps",this,10,1,40,0);
      better_maxReducecps = new DoubleValue(21,"MaxReduceCps",this,10,1,40,0);
      better_minNoramlcps = new DoubleValue(22,"MinReduceCps",this,10,1,40,0);

      gommeFix = new BooleanValue(3284, "GommeFix", this, true);
      grimfunni = new BooleanValue(2356, "GrimFunny", this, true);
      onlyAim = new BooleanValue(8764534, "OnlyAimTarget", this, false);
      nonSilentRotation = new BooleanValue(8764534, "NonSilentRotation", this, false);
      hitChance = new DoubleValue(7, "HitChance", this, 100.0, 0.0, 100.0, 0);
      randomStrength = new DoubleValue(8, "RStrength", this, 0.25, 0.01, 5.0, 2);
      player = new BooleanValue(9, "Player", this, true);
      mob = new BooleanValue(10, "Mob", this, true);
      animal = new BooleanValue(11, "Animal", this, true);
      villager = new BooleanValue(12, "Villager", this, true);
      armorStand = new BooleanValue(13, "ArmorStand", this, true);
      invisible = new BooleanValue(888, "Invisible", this, true);
      interpolation = new BooleanValue(14, "Interpolation", this, false);
      interpolation_YawMin = new DoubleValue(8166777, "YawMin", this, 170.0, 0.0, 360.0, 4);
      interpolation_YawMax = new DoubleValue(8166177, "YawMax", this, 180.0, 0.0, 360.0, 4);
      interpolation_PitchMin = new DoubleValue(8166377, "PitchMin", this, 170.0, 0.0, 360.0, 4);
      interpolation_PitchMax = new DoubleValue(5166777, "PitchMax", this, 180.0, 0.0, 360.0, 4);
      interp_heu_Min = new DoubleValue(1234688, "IHMin", this, 0.001, 0.0, 2.0, 6);
      interp_heu_Max = new DoubleValue(1234688, "IHMax", this, 2.0, 0.0, 6.0, 6);
      smoothBackRotate = new BooleanValue(15, "SmoothRotate", this, false);
      stopOnTarget = new BooleanValue(17, "StopOnTarget", this, false);
      testhit = new BooleanValue(951,"SmartHit (use v2 below)", this, false);
      clickMouse = new BooleanValue(6549,"RealClickMouse", this, false);
      legitPolarClick = new BooleanValue(1,"PolarClickMOde",this,true);
      perfectHit = new BooleanValue(90, "PerfectHit", this, true);
      perfectHitGomme = new BooleanValue(90, "PHIntave", this, true);
      smarthitv2 = new  BooleanValue(12521, "SmartHitv2", this, true);
      smarthitMode = new StringValue(5623456, "SmartHitMode", this, "Simple", new String[]{"Simple", "Strict"});
      autoResetTick = new  BooleanValue(76587, "ResetTick", this, true);
      resetTimer = new  BooleanValue(23478, "ResetTickTimer", this, false);
      resetDuration = new DoubleValue(234567, "ResetTickTime(ms)", this, 3500.0, 0.0, 10000.0, 0);
      advancedClicking = new BooleanValue(43566, "AdvancedClicking", this, false);
      cpsCAP = new DoubleValue(23465, "cpsCap", this, 18.0, 1.0, 40.0, 0);
      cpsCAPRMin = new DoubleValue(3145672, "cpsCapRMin", this, 18.0, 1.0, 40.0, 0);
      cpsCAPRMax = new DoubleValue(876534, "cpsCapRMax", this, 18.0, 1.0, 40.0, 0);
      spikes = new BooleanValue(43567563, "Spikes", this, false);
      spikesDelayMin = new DoubleValue(325436765, "SpikesDelayMin", this, 7000.0, 1.0, 10000.0, 0);
      spikesDelayMax = new DoubleValue(5347624, "SpikesDelayMax", this, 8500, 1.0, 10000.0, 0);
      spikesDurationMin = new DoubleValue(1321356785, "SpikesDurationMin", this, 2000.0, 1.0, 10000.0, 0);
      spikesDurationMax = new DoubleValue(23432543, "SpikesDurationMax", this, 3000.0, 1.0, 10000.0, 0);
      minSCPS = new DoubleValue(76234325, "minSCPS", this, 4.0, 1.0, 40.0, 0);
      maxSCPS = new DoubleValue(568346, "maxSCPS", this, 6.0, 1.0, 40.0, 0);
      drops = new BooleanValue(575686754, "Drops", this, false);
      dropsDelayMin = new DoubleValue(3456765, "DropsDelayMin", this, 7000.0, 1.0, 10000.0, 0);
      dropsDelayMax = new DoubleValue(756645367, "DropsDelayMax", this, 8500, 1.0, 10000.0, 0);
      dropsDurationMin = new DoubleValue(23564667, "DropsDurationMin", this, 2000.0, 1.0, 10000.0, 0);
      dropsDurationMax = new DoubleValue(875466, "DropsDurationMax", this, 3000.0, 1.0, 10000.0, 0);
      minDCPS = new DoubleValue(32453467, "minDCPS", this, 4.0, 1.0, 40.0, 0);
      maxDCPS = new DoubleValue(87656653, "maxDCPS", this, 6.0, 1.0, 40.0, 0);
      moveFix = new BooleanValue(18, "MoveFix", this, true);
      silentMoveFix = new BooleanValue(19, "SilentMove", this, true);
      bestHitVec = new BooleanValue(78, "AttackHitVelocity", this, true);
      smartAim = new BooleanValue(20, "SmartAimTarget", this, true);
      throughWalls = new BooleanValue(21, "ThroughWalls", this, false);
      slowDown = new BooleanValue(23, "SlowDown", this, true);
      coolDown = new BooleanValue(1338, "CoolDown", this, true);
      preHit = new BooleanValue(24, "PreHit", this, false);
      inInv = new BooleanValue(43, "InInv", this, false);
      this.player.setVisible(false);
      this.mob.setVisible(false);
      this.animal.setVisible(false);
      this.villager.setVisible(false);
      this.armorStand.setVisible(false);
      this.invisible.setVisible(false);
      randomize = new BooleanValue(44, "Randomize", this, false);
      block = new BooleanValue(45, "Block", this, false);
      multi = new BooleanValue(1337, "Multi", this, false);
      heuristics = new BooleanValue(46, "Heuristics", this, false);
      boxSize = new DoubleValue(345767, "BoxSize", this, 0.2, 0.0, 2.0, 4);
      hazeRange = new BooleanValue(4343905, "HazeRange", this, false);
      hazeAdd = new DoubleValue(4343906, "HazeAdd", this, 0.5, 0.0, 1.0, 2);
      hazeMax = new DoubleValue(4343907, "HazeMax", this, 4.5, 3.0, 6.0, 2);
      intave = new BooleanValue(77, "Intave", this, false);
      advancedRots = new BooleanValue(66, "AdvancedRots", this, true);
      rayTrace = new BooleanValue(1,"RayTrace",this,false);
      betterHit = new BooleanValue(2,"BetterHit",this,false);
      mode = new StringValue(99999999, "Mode", this, "Advanced", new String[]{"Basic", "Advanced"});
      movefixMode = new StringValue(42, "MovefixMode", this, "Basic", new String[]{"Basic", "Advanced"});
      targets = new BooleansSetting(31, "Targets", this, new Setting[]{this.player, this.mob, this.animal, this.villager, this.armorStand, this.invisible});
      sortMode = new StringValue(26, "TargetSort", this, "Distance", new String[]{"FOV", "Health", "Distance", "Best", "UltimateSwitch"});
      targetRandom = new StringValue(27, "Randomize", this, "Basic", new String[]{"None", "Basic", "Doubled", "OnlyRotation","noise1"});
      rangeMode = new StringValue(28, "RangeMode", this, "Legit", new String[]{"Legit", "Normal"});
      attackMode = new StringValue(30, "AttackMode", this, "Legit", new String[]{"Legit", "Pre", "Post"});
      blockMode = new StringValue(29, "BlockMode", this, "Basic", new String[]{"None","Fake", "Basic", "Intave", "BlocksMC", "Gomme1vs1", "Verus", "UpdatedNCP", "Custom"});
      smartBlock = new BooleanValue(342356, "SmartBlock", this, false);
      blockConditions = new BooleansSetting(47328, "BlockConditions", this, new Setting[] {this.healthLower, this.otherBlocking, this.gearDiff, this.health, this.rangeBlock});
      blockHealth = new DoubleValue(43443507, "BlockHealth", this, 10.0, 1.0, 20.0, 1);
      rangeBlockValue = new DoubleValue(4378962, "BlockRange", this, 3.0, 1.0, 6.0, 2);
      startBlock = new DoubleValue(38, "StartBlock", this, 9.0, 0.0, 10.0, 0);
      endBlock = new DoubleValue(39, "EndBlock", this, 2.0, 0.0, 10.0, 0);
      endBlockHitOnly = new DoubleValue(39, "Unblock", this, 8.0, 0.0, 10.0, 0);
      unblockHit = new BooleanValue(40, "UnblockHit", this, true);
      unblockHitOnly = new BooleanValue(41, "UnblockHitOnly", this, false);
      onWorld = new BooleanValue(123, "DisableOnWorld", this, false);
   }

   public BooleanValue onWorld;
   @EventTarget
   public void onWorld(EventWorld eventWorld) {
      if(onWorld.getBoolean()) {
         setToggled(false);
      }
   }

   @Override
   public void onEnable() {
      this.rotationUtil = new RotationUtil();
      if (mc.thePlayer != null) {
         this.rots = new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
         this.lastRots = new float[]{mc.thePlayer.prevRotationYaw, mc.thePlayer.prevRotationPitch};
      }

      this.range = this.rangeSetting.getValue();
      target = null;
      this.positions.clear();
      this.time = 0L;
      this.tick = -60;

      try {
         FileManager<Integer> fileManager = new FileManager<>();
         ArrayList<Integer> list = fileManager.readFileAll("gugustus/clickpattern", "ClickingPattern.json");
         this.recordedClicks = list.toArray();
      } catch (Exception var3) {
      }
   }

   @Override
   public void onDisable() {
      if(blockMode.getSelected().equals("BlocksMC") || blockMode.getSelected().equals("Intave")) {
         //mc.thePlayer.sendQueue.addToSendQueueDirect(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
         mc.thePlayer.stopUsingItem();
      }
      ItemRenderer.fakeBlocking = false;
      if (mc.thePlayer.inventory.getCurrentItem() != null
              && mc.thePlayer.inventory.getCurrentItem().getItem() != null
              && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), Keyboard.isKeyDown(1));
      }

      if(this.nonSilentRotation.getBoolean()) {
         Augustus.getInstance().getYawPitchHelper().realYaw = this.rots[0];
         Augustus.getInstance().getYawPitchHelper().realPitch = this.rots[1];
         Augustus.getInstance().getYawPitchHelper().realLastYaw = this.lastRots[0];
         Augustus.getInstance().getYawPitchHelper().realLastPitch = this.lastRots[1];
      }

      this.positions.clear();
      target = null;

      this.tick = 1;
   }

   @EventTarget
   public void onEventClickGui(EventClickGui eventClickGui) {
      this.range = this.rangeSetting.getValue();
   }

   @EventTarget
   public void onEventAttackSlowDown(EventAttackSlowdown attackSlowdown) {
      if (!this.slowDown.getBoolean()) {
         attackSlowdown.setSprint(true);
         attackSlowdown.setSlowDown(1.0);
      }
   }

   @EventTarget
   public void onEventTick(EventTick ticks) {
      if(tick <= 0) {
         tick += 1;
      }
   }

   @EventTarget
   public void onEventEarlyTick(EventEarlyTick eventTick) {
      if (mc.theWorld != null) {
      }

//      if(mc.thePlayer.isBlocking()) {
//          mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("[Gugustus]" + "Block"));
//      }
      if(mc.currentScreen == null) {
         if(this.target == null && this.onlyAim.getBoolean()) {
            Augustus.getInstance().getYawPitchHelper().realYaw = mc.thePlayer.rotationYaw;
            Augustus.getInstance().getYawPitchHelper().realPitch = mc.thePlayer.rotationPitch;
            Augustus.getInstance().getYawPitchHelper().realLastYaw = mc.thePlayer.prevRotationYaw;
            Augustus.getInstance().getYawPitchHelper().realLastPitch = mc.thePlayer.prevRotationPitch;
         }
      }
      if (mc.currentScreen == null && this.mode.getSelected().equals("Advanced")) {
         Object[] listOfTargets = null;
         if (mc.theWorld != null) {
            String lastBest = this.sortMode.getSelected();
            switch(lastBest) {
               case "FOV":
                  listOfTargets = mc.theWorld.loadedEntityList.stream().filter(this::canAttacked).sorted(Comparator.comparingDouble(this::fov)).toArray();
                  break;
               case "Health":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(entityx -> (double)((EntityLivingBase)entityx).getHealth()))
                          .toArray();
                  break;
               case "Distance":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(entityx -> (double)mc.thePlayer.getDistanceToEntity(entityx)))
                          .toArray();
                  break;
               case "Best":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(this::isBestTarget))
                          .toArray();
                  break;
               case "UltimateSwitch":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(this::ultimateTarget))
                          .toArray();
            }

            if (mc.theWorld != null && listOfTargets != null) {
               if(mm.arrayList.mode.getSelected().equalsIgnoreCase("Default")) {
                  this.setSuffix(this.mode.getSelected(), true);
               }else {
                  this.setSuffix(this.mode.getSelected(), true);
               }
            }
         }

         if (!this.canAttacked(target)) {
            target = null;
         }

         Vec3 lastBest = this.best;
         EntityLivingBase last = target;

         assert listOfTargets != null;

         if (listOfTargets.length > 0) {
            if (this.smartAim.getBoolean() && !this.throughWalls.getBoolean()) {
               boolean b = false;
               EntityLivingBase entity = (EntityLivingBase)listOfTargets[0];
               double ex = entity.posX;
               double ey = entity.posY + (double)entity.getEyeHeight();
               double ez = entity.posZ;
               if (this.bestHitVec.getBoolean()) {
                  Vec3 entityVec = RotationUtil.getBestHitVec(entity);
                  ex = entityVec.xCoord;
                  ey = entityVec.yCoord;
                  ez = entityVec.zCoord;
               }

               if (mc.thePlayer.canPosBeSeen(new Vec3(ex, ey, ez))) {
                  this.best = new Vec3(ex, ey, ez);
                  target = (EntityLivingBase)listOfTargets[0];
                  b = true;
               } else {
                  for(int i = 0; i < listOfTargets.length; ++i) {
                     AxisAlignedBB boundingBox = ((EntityLivingBase)listOfTargets[i]).getEntityBoundingBox();
                     this.best = null;
                     double nearest = 15.0;

                     for(double x = boundingBox.minX; x <= boundingBox.maxX; x += 0.07) {
                        for(double z = boundingBox.minZ; z <= boundingBox.maxZ; z += 0.07) {
                           for(double y = boundingBox.minY; y <= boundingBox.maxY; y += 0.07) {
                              Vec3 pos = new Vec3(x, y, z);
                              if (mc.thePlayer.canPosBeSeen(pos)) {
                                 Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
                                 double dist = Math.sqrt(Math.pow(x - eyes.xCoord, 2.0) + Math.pow(y - eyes.yCoord, 2.0) + Math.pow(z - eyes.zCoord, 2.0));
                                 if (dist <= nearest) {
                                    nearest = dist;
                                    this.best = pos;
                                 }
                              }
                           }
                        }
                     }

                     if (this.best != null) {
                        target = (EntityLivingBase)listOfTargets[i];
                        b = true;
                        break;
                     }
                  }
               }

               if (!b) {
                  target = null;
               }
            } else {
               target = (EntityLivingBase)listOfTargets[0];
            }
         }

         if (last != null && target != null && !target.getName().equals(last.getName()) && this.targetDelay.getValue() != 0.0) {
            if (!this.targetDelayTimer.reached((long)this.targetDelay.getValue() + RandomUtil.nextLong(0L, 60L))) {
               target = last;
               this.best = lastBest;
            } else {
               this.targetDelayTimer.reset();
            }
         }

         if (this.mode.getSelected().equals("Advanced")) {
            this.rotateNormal();
         }
      }
   }

   private void rotateNormal() {
      SecureRandom secureRandom = new SecureRandom();
      float deltaYaw = RandomUtil.nextFloat(this.yawSpeedMin.getValue() - 0.001F, this.yawSpeedMax.getValue()) / 2.0F
              + secureRandom.nextFloat()
              + RandomUtil.nextFloat(this.yawSpeedMin.getValue() - 0.001F, this.yawSpeedMax.getValue()) / 2.0F;
      float deltaPitch = RandomUtil.nextFloat(this.pitchSpeedMin.getValue() - 0.001F, this.pitchSpeedMax.getValue()) / 2.0F
              + secureRandom.nextFloat()
              + RandomUtil.nextFloat(this.pitchSpeedMin.getValue() - 0.001F, this.pitchSpeedMax.getValue()) / 2.0F;
      if (target != null) {
         this.backRotate = true;
         double distance = mc.thePlayer.getDistanceToEntity(target);
         if (distance < 0.4) {
            deltaPitch = RandomUtil.nextFloat(0.0F, 4.0F) / 2.0F + RandomUtil.nextFloat(0.0F, 4.0F) / 2.0F;
            deltaYaw = RandomUtil.nextFloat(0.0F, 4.0F) / 2.0F + RandomUtil.nextFloat(0.0F, 4.0F) / 2.0F;
         }

         float[] floats = this.rotationUtil.faceEntityCustomB(target, deltaYaw, deltaPitch, this.rots[0], this.rots[1], this.targetRandom.getSelected(), this.interpolation.getBoolean(), (float)this.interpolation_YawMin.getValue(), (float)this.interpolation_YawMax.getValue(), (float)this.interpolation_PitchMin.getValue(), (float)this.interpolation_PitchMax.getValue(), this.interp_heu_Min.getValue(), this.interp_heu_Max.getValue(), this.smartAim.getBoolean(), this.stopOnTarget.getBoolean(), (float)this.randomStrength.getValue(), this.best, this.throughWalls.getBoolean(), this.advancedRots.getBoolean(), this.heuristics.getBoolean(), this.boxSize.getValue(), this.intave.getBoolean(), this.bestHitVec.getBoolean());
         if (floats == null) {
            this.rots = this.lastRots;
            this.setRotation();
            this.lastRots = this.rots;
            target = null;
            return;
         }

         this.lastRots = this.rots;
         this.rots = floats;
         this.setRotation();
      } else if (this.smoothBackRotate.getBoolean()) {
         if (this.smmothRotateFlag) {
            if (this.rots[0] % 360.0F <= Augustus.getInstance().getYawPitchHelper().realYaw % 360.0F + 20.0F && this.rots[0] % 360.0F > Augustus.getInstance().getYawPitchHelper().realYaw % 360.0F - 20.0F && this.rots[1] % 360.0F <= Augustus.getInstance().getYawPitchHelper().realPitch % 360.0F + 20.0F && this.rots[1] % 360.0F > Augustus.getInstance().getYawPitchHelper().realPitch % 360.0F - 20.0F) {
               this.smmothRotateFlag = false;
               this.resetRotation();
            } else {
               float[] f = this.rotationUtil.backRotate(deltaYaw, deltaPitch, this.rots[0], this.rots[1], Augustus.getInstance().getYawPitchHelper().realYaw, Augustus.getInstance().getYawPitchHelper().realPitch);
               this.lastRots = this.rots;
               this.rots = f;
               this.setRotation();
            }
         } else {
            this.resetRotation();
         }
      } else {
         this.resetRotation();
      }
   }

   private void basicMode() {
      if (this.mode.getSelected().equals("Basic")) {
         Object[] listOfTargets = null;
         if (mc.theWorld != null) {
            String var2 = this.sortMode.getSelected();
            switch(var2) {
               case "FOV":
                  listOfTargets = mc.theWorld.loadedEntityList.stream().filter(this::canAttacked).sorted(Comparator.comparingDouble(this::fov)).toArray();
                  break;
               case "Health":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(entity -> (double)((EntityLivingBase)entity).getHealth()))
                          .toArray();
                  break;
               case "Distance":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(entity -> (double)mc.thePlayer.getDistanceToEntity(entity)))
                          .toArray();
                  break;
               case "Best":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(this::isBestTarget))
                          .toArray();
                  break;
               case "UltimateSwitch":
                  listOfTargets = mc.theWorld
                          .loadedEntityList
                          .stream()
                          .filter(this::canAttacked)
                          .sorted(Comparator.comparingDouble(this::ultimateTarget))
                          .toArray();
            }

            if (listOfTargets != null) {
               this.setSuffix(Math.min(listOfTargets.length, 9) + "", true);
            }
         }

         if (!this.canAttacked(target)) {
            target = null;
         }

         assert listOfTargets != null;

         if (listOfTargets.length > 0) {
            target = (EntityLivingBase)listOfTargets[0];
         }

         if (target == null) {
            this.lastTarget = target;
         } else {
            this.rots = this.rotationUtil.basicRotation(target, this.rots[0], this.rots[1], this.randomize.getBoolean());
         }
      }
   }

   @EventTarget
   public void onEventClick(EventClick eventClick) {
      if(this.onlyAim.getBoolean())
         return;
      if (target != null && !this.isScaffoldToggled() && mc.currentScreen == null) {
         eventClick.setCanceled(true);
      }

      if (this.attackMode.getSelected().equalsIgnoreCase("Legit") && this.mode.getSelected().equals("Advanced")) {
         this.attack();
      }

      if(testhit.getBoolean() &&  mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
         EntityLivingBase entities = (EntityLivingBase)mc.objectMouseOver.entityHit;
         if(entities.hurtTime == 0 || mc.thePlayer.hurtTime == 0) {
            hitChance.setValue(35);
            System.out.println("Working Hit Entity Hurttime 0");
         } else if (mc.thePlayer.hurtTime == 1 || mc.thePlayer.hurtTime == 2) {
            hitChance.setValue(75);
            System.out.println("Working Player Got Hit By Entity [1,2]");
         } else if (mc.thePlayer.hurtTime == 3 ||  mc.thePlayer.hurtTime == 4) {
            hitChance.setValue(80);
            System.out.println("Working Player Got Hit By Entity [3,4]");
         } else if (mc.thePlayer.hurtTime == 5 ||   mc.thePlayer.hurtTime == 6 ||   mc.thePlayer.hurtTime == 7 ||   mc.thePlayer.hurtTime == 8 ||   mc.thePlayer.hurtTime == 9 ||   mc.thePlayer.hurtTime == 10) {
            System.out.println("Working Player Got Hit By Entity [5,6,7,8,9,10]");
            hitChance.setValue(90);
         } else {
            hitChance.setValue(100);
         }
      }

      if(blockMode.getSelected().equals("BlocksMC")) {
         if(BlockRequirementMet()) {
            mc.thePlayer.sendQueue.addToSendQueueDirect(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
         }
      }

      if (this.hazeRange.getBoolean()) {
         if (target != null && target.hurtTime == 10) {
            this.range = Math.min(this.range + this.hazeAdd.getValue(), this.hazeMax.getValue());
            this.lastTime = System.currentTimeMillis();
         }

         if (target != this.lastTarget) {
            this.range = this.rangeSetting.getValue();
         }

         if (Math.abs(System.currentTimeMillis() - this.lastTime) > 1000L) {
            this.range = this.rangeSetting.getValue();
         }
      } else {
         this.range = this.rangeSetting.getValue();
      }
   }

   @EventTarget
   public void onEventPostMotion(EventPostMotion eventPostMotion) {
      if (this.attackMode.getSelected().equalsIgnoreCase("Post") && this.mode.getSelected().equals("Advanced")) {
         this.attack();
      }

      if (this.mode.getSelected().equals("Basic") && !this.isScaffoldToggled()) {
         if (!this.inInv.getBoolean() && mc.currentScreen != null) {
            return;
         }

         if (target == null) {
            return;
         }

         if (this.block.getBoolean()) {
            this.block();
         }
      }

      if (this.mode.getSelected().equals("Advanced")
              && !this.isScaffoldToggled()
              && target != null
              && mc.thePlayer.inventory.getCurrentItem() != null
              && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword
              && (this.blockMode.getSelected().equals("Basic") || this.blockMode.getSelected().equals("UpdatedNCP") || this.blockMode.getSelected().equals("Gomme1vs1"))) {
         this.block();
      }
   }

   @EventTarget
   public void onEventPreMotion(EventPreMotion eventPreMotion) {
      if (target != null && !this.isScaffoldToggled()) {
         if(BlockRequirementMet()) {
            String eventAttackEntity = this.blockMode.getSelected();
            switch(eventAttackEntity) {
               case "BlocksMC": {
                  ItemRenderer.fakeBlocking = true;
                  break;
               }
               case "Intave":
                  ItemRenderer.fakeBlocking = true;
                  if (mc.thePlayer.getHeldItem() != null && (target != null || this.ssBlocking)) {
                     if (this.ssBlocking) {
                        mc.thePlayer
                                .sendQueue
                                .addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, mc.thePlayer.getPosition(), EnumFacing.DOWN));
                        this.ssBlocking = false;
                     } else {
                        mc.rightClickMouse();
                        this.ssBlocking = true;
                     }
                  }
            }
         }
      }

      if (this.attackMode.getSelected().equalsIgnoreCase("Pre") && this.mode.getSelected().equals("Advanced")) {
         this.attack();
      }

      if (this.mode.getSelected().equals("Basic")) {
         if (!this.inInv.getBoolean() && mc.currentScreen != null) {
            return;
         }

         this.basicMode();
         if (target == null) {
            this.resetRotation();
            return;
         }

         eventPreMotion.setYaw(this.rots[0]);
         eventPreMotion.setPitch(this.rots[1]);
         mc.thePlayer.rotationYawHead = this.rots[0];
         mc.thePlayer.rotationPitchHead = this.rots[1];
         mc.thePlayer.renderYawOffset = this.rots[0];
         this.lastRots = this.rots;
         if (this.hitTimeHelper.reached(this.randomDelay)) {
            if (this.block.getBoolean()) {
               this.unBlock();
            }

            if(this.clickMouse.getBoolean()) {
               mc.clickMouse();
            }
            mc.thePlayer.swingItem();
            EventAttackEntity eventAttackEntity = new EventAttackEntity(this.target, !this.attackMode.getSelected().equals("EventPostMove"));
            if (this.multi.getBoolean()) {
               Object[] listOfTargets = mc.theWorld
                       .loadedEntityList
                       .stream()
                       .filter(this::canAttacked)
                       .sorted(Comparator.comparingDouble(this::ultimateTarget))
                       .toArray();

               for(Object object : listOfTargets) {
                  if (object instanceof Entity) {
                     Entity entity = (Entity)object;
                     if ((double)mc.thePlayer.getDistanceToEntity(entity) <= this.range) {
                        EventClickKillAura eventClickKillAura = new EventClickKillAura();
                        EventHandler.call(eventClickKillAura);
                        mc.thePlayer.sendQueue.addToSendQueue(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
                     }
                  }
               }
            } else if (this.slowDown.getBoolean()) {
               if ((double)mc.thePlayer.getDistanceToEntity(target) <= this.range) {
                  mc.playerController.attackEntity(mc.thePlayer, target);
                  EventHandler.call(eventAttackEntity);
               }
            } else if ((double)mc.thePlayer.getDistanceToEntity(target) <= this.range) {
               EventClickKillAura eventClickKillAura = new EventClickKillAura();
               EventHandler.call(eventClickKillAura);
               mc.thePlayer.sendQueue.addToSendQueue(new C02PacketUseEntity(target, C02PacketUseEntity.Action.ATTACK));
               EventHandler.call(eventAttackEntity);
            }

            this.setRandomDelay();
            this.hitTimeHelper.reset();
         }
      }
   }

   @EventTarget
   public void onEventMove(EventMove eventMove) {
      if (mc.currentScreen == null
              && target != null
              && this.mode.getSelected().equals("Advanced")
              && !this.isScaffoldToggled()
              && !mm.targetStrafe.isToggled()
              && !this.moveFix.getBoolean()) {
         eventMove.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @EventTarget
   public void onEventJump(EventJump eventJump) {
      if (mc.currentScreen == null
              && target != null
              && this.mode.getSelected().equals("Advanced")
              && !this.isScaffoldToggled()
              && !mm.targetStrafe.isToggled()
              && !this.moveFix.getBoolean()) {
         eventJump.setYaw(Augustus.getInstance().getYawPitchHelper().realYaw);
      }
   }

   @EventTarget
   public void onEventSilentMove(EventSilentMove eventSilentMove) {
      if ((target != null || this.smoothBackRotate.getBoolean() && this.smmothRotateFlag) && this.mode.getSelected().equals("Advanced") && this.scaffoldOFF() && !mm.targetStrafe.isToggled() && this.moveFix.getBoolean() && this.silentMoveFix.getBoolean()) {
         eventSilentMove.setSilent(true);
      }

   }

   boolean shouldHit() {
      if(this.onlyAim.getBoolean()) {
         return false;
      }
      if (this.perfectHit.getBoolean()) {
         if (this.perfectHitGomme.getBoolean()) {
            MovingObjectPosition objectPosition = RayTraceUtil.rayCast(2.0F, this.rots);
            if (objectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                    && mc.objectMouseOver.entityHit instanceof EntityLivingBase
                    && mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
               return false;
            }
         }

         if (mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
            EntityLivingBase entity = (EntityLivingBase)mc.objectMouseOver.entityHit;
            if (entity.hurtTime == 0 || entity.hurtTime == 1) {
               return true;
            }
         }

         if (this.gommeFix.getBoolean() && target.hurtTime == 4) {
            return false;
         }

         if(this.smarthitv2.getBoolean() ) {
            if(this.smarthitMode.getSelected().equalsIgnoreCase("Simple")) {
               if (mc.thePlayer.hurtTime >= 1) {
                  tick = -60;
                  return true;
               }

               if(this.resetTimer.getBoolean() && this.smartHitTimeHelper.reached((long) this.resetDuration.getValue())) {
                  tick = -60;
                  this.smartHitTimeHelper.reset();
                  return true;
               }

               if(this.autoResetTick.getBoolean() && target != lastTarget) {
                  tick = -60;
                  return true;
               }

               if (this.target.hurtTime >= 1 && tick == 1) {
                  return false;
               }
            }else {
               if(this.target.hurtTime >= 2 && tick == 1) {
                  return false;
               }
               if (mc.thePlayer.hurtTime >= 1 ) {
                  this.tick = -45;
                  return true;
               }
               if(this.target.hurtTime >= 3 && !this.target.onGround && mc.thePlayer.getDistanceToEntity(target) >= 2.5 && mc.thePlayer.getDistanceToEntity(target) >= 3.0) {
                  return false;

               }
               if(mc.thePlayer.hurtTime == 0 && this.target.hurtTime >= 3) {
                  return false;
               }
               if(mc.thePlayer.hurtTime == 2 && this.target.hurtTime == 4) {
                  return false;
               } else if (mc.thePlayer.hurtTime == 3 && this.target.hurtTime == 5) {
                  return false;
               } else if (mc.thePlayer.hurtTime >= 5 && this.target.hurtTime >= 7) {
                  return false;
               } else {
                  return true;
               }
            }
         }

      }

      return this.hitTimeHelper.reached(this.randomDelay) || this.hittedTimeHelper.reached(1000L);
   }

   private void attack() {
      ItemRenderer.fakeBlocking = false;
      if (mc.currentScreen == null) {
         if (target != null && !this.isScaffoldToggled()) {
            if (this.shouldHit()) {
               label151:
               if (mc.thePlayer.inventory.getCurrentItem() != null
                       && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword
                       && !this.isScaffoldToggled()) {
                  String var1 = this.blockMode.getSelected();
                  switch(var1) {
                     case "UpdatedNCP": {
                        if(BadPacket.bad(false, true, true, true, true)) {
                           return;
                        }
                        break;
                     }
                     case "Basic":
                        this.unBlock();
                        this.rawHit();
                        this.hitTimeHelper.reset();
                        break label151;
                     case "Verus":
                        this.rawHit();
                        this.hitTimeHelper.reset();
                        if (mc.thePlayer.isSwingInProgress
                                && mc.thePlayer.hurtTime != 0
                                && mc.thePlayer.getHeldItem() != null
                                && mc.thePlayer.getHeldItem().getItem() instanceof ItemSword) {
                           KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
                        }
                        break label151;
                     case "Custom":
                        if (this.unblockHit.getBoolean()) {
                           if (this.unblockHitOnly.getBoolean()) {
                              if ((double) target.hurtTime <= this.endBlockHitOnly.getValue()) {
                                 this.unBlock();
                                 this.rawHit();
                                 if(BlockRequirementMet()) {
                                    mc.rightClickMouse();
                                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
                                 }
                              }
                           } else if ((double) target.hurtTime <= this.endBlock.getValue()) {
                              if (mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                                 KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
                                 if ((double) target.hurtTime < this.endBlock.getValue()) {
                                    this.rawHit();
                                 }
                              } else {
                                 if(BlockRequirementMet())
                                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
                              }
                           } else if ((double) target.hurtTime == this.startBlock.getValue()) {
                              if(BlockRequirementMet()) {
                                 mc.rightClickMouse();
                                 KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
                              }
                           }
                        } else {
                           if(BlockRequirementMet())
                              KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
                           this.rawHit();
                        }
                        break label151;
                  }

                  if (mc.thePlayer.isUsingItem()) {
                     if (!mc.gameSettings.keyBindUseItem.isKeyDown()) {
                        mc.playerController.onStoppedUsingItem(mc.thePlayer);
                     }

                     while(mc.gameSettings.keyBindAttack.isPressed()) {
                     }

                     while(mc.gameSettings.keyBindUseItem.isPressed()) {
                     }

                     while(mc.gameSettings.keyBindPickBlock.isPressed()) {
                     }
                  } else {
                     while(mc.gameSettings.keyBindAttack.isPressed()) {
                     }

                     this.rawHit();

                     while(mc.gameSettings.keyBindUseItem.isPressed()) {
                        mc.rightClickMouse();
                     }

                     while(mc.gameSettings.keyBindPickBlock.isPressed()) {
                        mc.middleClickMouse();
                     }
                  }

                  if (mc.gameSettings.keyBindUseItem.isKeyDown() && mc.getRightClickDelayTimer() == 0 && !mc.thePlayer.isUsingItem()) {
                     mc.rightClickMouse();
                  }
               } else {
                  ItemRenderer.fakeBlocking = false;
                  if (mc.thePlayer.isUsingItem()) {
                     if (!mc.gameSettings.keyBindUseItem.isKeyDown()) {
                        mc.playerController.onStoppedUsingItem(mc.thePlayer);
                     }

                     while(mc.gameSettings.keyBindAttack.isPressed()) {
                     }

                     while(mc.gameSettings.keyBindUseItem.isPressed()) {
                     }

                     while(mc.gameSettings.keyBindPickBlock.isPressed()) {
                     }
                  } else {
                     while(mc.gameSettings.keyBindAttack.isPressed()) {
                     }

                     this.rawHit();

                     while(mc.gameSettings.keyBindUseItem.isPressed()) {
                        mc.rightClickMouse();
                     }

                     while(mc.gameSettings.keyBindPickBlock.isPressed()) {
                        mc.middleClickMouse();
                     }
                  }

                  if (mc.gameSettings.keyBindUseItem.isKeyDown() && mc.getRightClickDelayTimer() == 0 && !mc.thePlayer.isUsingItem()) {
                     mc.rightClickMouse();
                  }
               }

               this.setRandomDelay();
               this.hitTimeHelper.reset();
            } else {
               this.time = 0L;
            }
         } else if (mc.thePlayer.inventory.getCurrentItem() != null
                 && mc.thePlayer.inventory.getCurrentItem().getItem() != null
                 && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword
                 && !this.isScaffoldToggled()) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), Mouse.isButtonDown(1));
         }

         mc.sendClickBlockToController(false);
      }
   }

   private void rawHit() {
      if(!this.grimfunni.getBoolean()) {
         if (this.hitChance((int) this.hitChance.getValue())) {
            if (!this.rangeMode.getSelected().equals("Normal") || (double) mc.thePlayer.getDistanceToEntity(target) < this.range) {
               if (this.preHit.getBoolean() || mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                  if (mc.objectMouseOver == null
                          || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                          || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)
                          || (!mm.teams.isToggled() || !mm.teams.getTeamMates().contains(mc.objectMouseOver.entityHit))
                          && (!mm.midClick.isToggled() || !MidClick.friends.contains(mc.objectMouseOver.entityHit.getName()) || mm.midClick.noFiends)) {
                     if (this.coolDown.getBoolean()) {
                        int tickCounter = 1;
                        if (mc.thePlayer.getCurrentEquippedItem() != null
                                && (
                                mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemSword
                                        || mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemTool
                        )) {
                           tickCounter = mc.thePlayer.getCurrentEquippedItem().getItem().coolDownTicks;
                           if (mc.thePlayer.ticksSinceLastSwing >= tickCounter) {
                              mc.clickMouse();
                           }
                        } else {
                           mc.clickMouse();
                        }
                     } else {
                        mc.clickMouse();
                     }

                     this.hittedTimeHelper.reset();
                     if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                        this.lastTarget = target;
                     }
                  }
               } else {
                  this.lastTarget = target;
               }
            }
         }
      } else {
         for(int i = 0; i < 3; i++) {
            if (this.hitChance((int) this.hitChance.getValue())) {
               if (!this.rangeMode.getSelected().equals("Normal") || (double) mc.thePlayer.getDistanceToEntity(target) < this.range) {
                  if (this.preHit.getBoolean() || mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                     if (mc.objectMouseOver == null
                             || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                             || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)
                             || (!mm.teams.isToggled() || !mm.teams.getTeamMates().contains(mc.objectMouseOver.entityHit))
                             && (!mm.midClick.isToggled() || !MidClick.friends.contains(mc.objectMouseOver.entityHit.getName()) || mm.midClick.noFiends)) {
                        if (this.coolDown.getBoolean()) {
                           int tickCounter = 1;
                           if (mc.thePlayer.getCurrentEquippedItem() != null
                                   && (
                                   mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemSword
                                           || mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemTool
                           )) {
                              tickCounter = mc.thePlayer.getCurrentEquippedItem().getItem().coolDownTicks;
                              if (mc.thePlayer.ticksSinceLastSwing >= tickCounter) {
                                 mc.clickMouse();
                              }
                           } else {
                              mc.clickMouse();
                           }
                        } else {
                           mc.clickMouse();
                        }

                        this.hittedTimeHelper.reset();
                        if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                           this.lastTarget = target;
                        }
                     }
                  } else {
                     this.lastTarget = target;
                  }
               }
            }
         }
      }
   }

   public double calculateCPS(double min, double max) {
      double minValue = min;
      double maxValue = max;
      if (minValue == 0.0 && maxValue == 0.0) {
         return 100000.0;
      } else {
         if (minValue > maxValue) {
            minValue = maxValue;
         }

         if (maxValue < minValue) {
            maxValue = minValue;
         }

         if (this.cpsRandomizationTimer.hasTimeElapsed(150.0, true)) {
            this.randomCPS = (double)Math.round(minValue + (new Random()).nextDouble() * (maxValue - minValue));
         }

         double delay = 1000.0 / this.randomCPS;
         delay -= 3.0;
         delay = (double)Math.round(delay);
         return delay;
      }
   }

   private void block() {
      if(BlockRequirementMet()) {
         if (mc.thePlayer != null
                 && mc.thePlayer.inventory != null
                 && mc.thePlayer.inventory.getCurrentItem() != null
                 && mc.thePlayer.inventory.getCurrentItem().getItem() != null
                 && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword) {
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem());
         }
      }
   }

   private void unBlock() {
      mc.playerController.onStoppedUsingItem(mc.thePlayer);
   }

   public void normalClick() {
      if (this.clickTimer.hasTimeElapsed(this.calculateCPS(this.minCPS.getValue(), this.maxCPS.getValue()), true)) {
         ++this.attackTimes;
      }
   }

   public void advancedClick() {
      int perfectHitHurtTime = 2;
      boolean stop = false;
      if (this.betterHit.getBoolean()) {
         Entity rayTracedEntity = RotationUtil.rayTrace(this.rangeSetting.getValue(), new float[]{RotationUtil.serverYaw, RotationUtil.serverPitch});
         if (this.rayTrace.getBoolean()) {
            if ((rayTracedEntity == this.target || this.mc.objectMouseOver.entityHit == this.target) && this.target != null && rayTracedEntity instanceof EntityLivingBase) {
               EntityLivingBase entity = (EntityLivingBase)rayTracedEntity;
               if (entity.hurtTime <= perfectHitHurtTime) {
                  this.attackTimes = 1;
                  stop = true;
               }
            }
         } else if (this.target != null && this.target.hurtTime <= perfectHitHurtTime) {
            this.attackTimes = 1;
            stop = true;
         }
      }

      if (!stop) {
         if (this.mc.thePlayer.hurtTime == 0) {
            if (this.clickTimer.hasTimeElapsed(this.calculateCPS(this.better_minReducecps.getValue(), this.better_maxNoramlcps.getValue()), true)) {
               ++this.attackTimes;
            }
         } else if (this.clickTimer.hasTimeElapsed(this.calculateCPS(this.better_minNoramlcps.getValue(), this.better_maxReducecps.getValue()), true)) {
            ++this.attackTimes;
         }
      }

   }

   private void setRandomDelay() {
      long clickDelay = 300L;
      if (!this.legitPolarClick.getBoolean()) {
         if (this.minDelay.getValue() == 0.0 && this.maxDelay.getValue() == 0.0) {
            this.randomDelay = 0L;
         } else if (Math.abs(this.minDelay.getValue() - this.maxDelay.getValue()) > 0.0) {
            this.randomDelay = (long)RandomUtil.nextSecureInt((int) this.minDelay.getValue(), (int) this.maxDelay.getValue());
         } else {
            this.randomDelay = (long) this.minDelay.getValue();
         }
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("LegitSimulateClick")) {
         Random random = new Random();
         int delay = random.nextInt(8);
         boolean bl = delay < 6;
         if (bl) {
            if (++clicked >= MathUtils.getCpsGroup().length) {
               clicked = random.nextInt(3);
            }
            clickDelay = MathUtils.getCpsGroup()[clicked];
         } else {
            if (++clicked2 >= MathUtils.getCpsGroup2().length) {
               clicked2 = random.nextInt(3);
            }
            clickDelay = MathUtils.getCpsGroup2()[clicked2];
         }
         clickDelay += random.nextInt(10) - 5;
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("GaussianFunction")) {
         Random random = new Random();
         int minCps = (int) minGFuctionCps.getValue();
         int maxCps = (int) maxGFuctionCps.getValue();
         int value = random.nextInt(maxCps - minCps) + minCps;
         long clickDelayB = (long) (1000.0 / MathUtils.calculateGaussianDistribution(value, GFunction.getValue()));
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("Function")) {
         long clickDelayB = calculateClickDelay(
                 (int) minRandomCps.getValue(),
                 (int) maxRandomCps.getValue(),
                 (float) minRandomOff.getValue(),
                 (float) maxRandomOff.getValue()
         );
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("HurtTime")) {
         EntityLivingBase currentTarget = null;
         long clickDelayB = calculateClickDelay((int) minHurtTimeCps.getValue(), (int) maxHurtTimeCps.getValue(),currentTarget );
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("Advanced")) {
            this.advancedClick();
         } else {
            this.normalClick();
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("LegitJitter")) {
         int delayC = 0;
         Random random = new Random();
         if (random.nextInt(14) <= 3) {
            if (random.nextInt(3) == 1) {
               delayC = random.nextInt(102 - 98) + 98;
            } else {
               delayC = random.nextInt(117 - 114) + 114;
            }
         } else {
            if (random.nextInt(4) == 1) {
               delayC = random.nextInt(69 - 64) + 64;
            } else {
               delayC = random.nextInt(85 - 83) + 83;
            }
         }
         int clickDelayB = delayC;
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("Noraml")) {
         if (this.minCPS.getValue() == 0.0 && this.maxCPS.getValue() == 0.0) {
            this.randomDelay = 0L;
         } else if (Math.abs(this.minCPS.getValue() - this.maxCPS.getValue()) > 0.0) {
            this.randomDelay = (long) RandomUtil.nextSecureDouble((long) (1000.0 / this.minCPS.getValue()), (long) (1000.0 / this.maxCPS.getValue()));
         } else {
            this.randomDelay = (long) (1000.0 / this.minCPS.getValue());
         }
      }
      if (this.clickMode.getSelected().equalsIgnoreCase("Delay")){
         if (this.minDelay.getValue() == 0.0 && this.maxDelay.getValue() == 0.0) {
            this.randomDelay = 0L;
         } else if (Math.abs(this.minDelay.getValue() - this.maxDelay.getValue()) > 0.0) {
            this.randomDelay = (long) RandomUtil.nextSecureInt((int) this.minDelay.getValue(), (int) this.maxDelay.getValue());
         } else {
            this.randomDelay = (long) this.minDelay.getValue();
         }
      }

      //advancedClicking
      if(this.advancedClicking.getBoolean()) {
         if(this.spikes.getBoolean()) {
            if(spikesDelayTimeHelper.reached(nextSpikeDelay) || !spikesDurationTimeHelper.reached(spikeDuration) && !dropCPS) {
               long spikeCPS = 0;
               if(this.minSCPS.getValue() < this.maxSCPS.getValue()) {
                  spikeCPS = (long)RandomUtil.nextSecureDouble((long)(this.minSCPS.getValue()), (long)(this.maxSCPS.getValue()));
               }else {
                  GeneralNotifyManager.addNotification("Killaura CPS Spikes setting error.", NotificationType.Error);
                  spikeCPS = (long)(this.minSCPS.getValue());
               }
               double expectedCPS = (int)(1000.0 / this.randomDelay) + spikeCPS;
               long processedDelay = (long) (1000.0 / expectedCPS);
               this.randomDelay = (long) (1000.0 / expectedCPS);
//    			  ChatUtil.sendChat("spike");
               this.spikeCPS = true;

               if(spikesDurationTimeHelper.reached(spikeDuration)) {
                  //resetting the timer
                  if(this.spikesDelayMin.getValue() < this.spikesDelayMax.getValue()) {
                     nextSpikeDelay = (long)RandomUtil.nextSecureDouble((long)(this.spikesDelayMin.getValue()), (long)(this.spikesDelayMax.getValue()));
                  }else {
                     GeneralNotifyManager.addNotification("Killaura CPS Spikes setting error.", NotificationType.Error);
                     nextSpikeDelay = (long)this.spikesDelayMin.getValue();
                  }
                  if(this.spikesDurationMin.getValue() < this.spikesDurationMax.getValue()) {
                     spikeDuration = (long)RandomUtil.nextSecureDouble((long)(this.spikesDurationMin.getValue()), (long)(this.spikesDurationMax.getValue()));
                  }else {
                     GeneralNotifyManager.addNotification("Killaura CPS Spikes setting error.", NotificationType.Error);
                     spikeDuration = (long)this.spikesDurationMin.getValue();
                  }
                  this.spikeCPS = false;
                  spikesDurationTimeHelper.reset();
                  spikesDelayTimeHelper.reset();
               }
            }
         }
         if(this.drops.getBoolean()) {
            if(dropsDelayTimeHelper.reached(nextDropDelay) || !dropsDurationTimeHelper.reached(dropDuration) && !spikeCPS) {
               long dropCPS = 0;
               if(this.minSCPS.getValue() < this.maxSCPS.getValue()) {
                  dropCPS = (long)RandomUtil.nextSecureDouble((long)(this.minSCPS.getValue()), (long)(this.maxSCPS.getValue()));
               }else {
                  GeneralNotifyManager.addNotification("Killaura CPS drops setting error.", NotificationType.Error);
                  dropCPS = (long)(this.minSCPS.getValue());
               }
               double expectedCPS = (int)(1000.0 / this.randomDelay) - dropCPS;
               long processedDelay = (long) (1000.0 / expectedCPS);
               this.randomDelay = (long) (1000.0 / expectedCPS);
//    			  ChatUtil.sendChat("drop");
               this.dropCPS = true;

               if(dropsDurationTimeHelper.reached(dropDuration)) {
                  //resetting the timer
                  if(this.dropsDelayMin.getValue() < this.dropsDelayMax.getValue()) {
                     nextDropDelay = (long)RandomUtil.nextSecureDouble((long)(this.dropsDelayMin.getValue()), (long)(this.dropsDelayMax.getValue()));
                  }else {
                     GeneralNotifyManager.addNotification("Killaura CPS Drops setting error.", NotificationType.Error);
                     nextDropDelay = (long)this.dropsDelayMin.getValue();
                  }
                  if(this.dropsDurationMin.getValue() < this.dropsDurationMax.getValue()) {
                     dropDuration = (long)RandomUtil.nextSecureDouble((long)(this.dropsDurationMin.getValue()), (long)(this.dropsDurationMax.getValue()));
                  }else {
                     GeneralNotifyManager.addNotification("Killaura CPS Drops setting error.", NotificationType.Error);
                     dropDuration = (long)this.dropsDurationMin.getValue();
                  }
                  this.dropCPS = false;
                  dropsDurationTimeHelper.reset();
                  dropsDelayTimeHelper.reset();
               }
            }
         }

         if(this.cpsCAP.getValue() > 0 && 1000.0 / this.randomDelay > this.cpsCAP.getValue()) {
//			  ChatUtil.sendChat("cap");
            if(!(this.cpsCAPRMin.getValue() > this.cpsCAP.getValue() && this.cpsCAPRMax.getValue() > this.cpsCAP.getValue())) {
               this.randomDelay = (long)RandomUtil.nextSecureDouble((long)(1000.0 / this.cpsCAPRMin.getValue()), (long)(1000.0 / this.cpsCAPRMax.getValue()));
            }else {
               GeneralNotifyManager.addNotification("Killaura CPS CAP setting error.", NotificationType.Error);
               this.randomDelay = (long)(1000.0 / this.cpsCAP.getValue());
            }
         }
      }

//      ChatUtil.sendChat(this.roundToPlace((double)(1000.0 / this.randomDelay), 2) + "");
   }

   public static long calculateClickDelay(int minCps, int maxCps, EntityLivingBase currentTarget) {
      Random random = new Random();
      long l = 1000 / random.nextInt(maxCps - minCps + 1) + minCps; // ç”Ÿæˆ�éš�æœºå»¶è¿Ÿ
      int n;

      if (currentTarget != null) {
         n = currentTarget.field_70737_aN * random.nextInt(15 - (-10) + 1) - 10; // ç”Ÿæˆ�éš�æœºå��ç§»é‡�
      } else {
         n = random.nextInt(15 - (-15) + 1) - 15; // ç”Ÿæˆ�éš�æœºå��ç§»é‡�
      }

      return l + n;
   }


   private double roundToPlace(double value, int places) {
      if (places < 0) {
         throw new IllegalArgumentException();
      }
      BigDecimal bd = new BigDecimal(value);
      bd = bd.setScale(places, RoundingMode.HALF_UP);
      return bd.doubleValue();
   }

   private boolean hitChance(int hitChance) {
      int randomNumber = ThreadLocalRandom.current().nextInt(0, 99);
      return randomNumber <= hitChance;
   }

   private void setRotation() {
      if (!this.isScaffoldToggled()) {
         mc.thePlayer.rotationYaw = this.rots[0];
         mc.thePlayer.rotationPitch = this.rots[1];
         mc.thePlayer.prevRotationYaw = this.lastRots[0];
         mc.thePlayer.prevRotationPitch = this.lastRots[1];
         if(this.nonSilentRotation.getBoolean()) {
            Augustus.getInstance().getYawPitchHelper().realYaw = this.rots[0];
            Augustus.getInstance().getYawPitchHelper().realPitch = this.rots[1];
            Augustus.getInstance().getYawPitchHelper().realLastYaw = this.lastRots[0];
            Augustus.getInstance().getYawPitchHelper().realLastPitch = this.lastRots[1];
         }
      } else {
         this.resetRotation();
      }
   }

   private void resetRotation() {
      this.rots = this.lastRots;
      this.rots[0] = Augustus.getInstance().getYawPitchHelper().realYaw;
      this.rots[1] = Augustus.getInstance().getYawPitchHelper().realPitch;
      this.lastRots[0] = Augustus.getInstance().getYawPitchHelper().realLastYaw;
      this.lastRots[1] = Augustus.getInstance().getYawPitchHelper().realLastPitch;
   }

   private boolean canAttacked(Entity entity) {
      if (entity instanceof EntityLivingBase) {
         if (entity.isInvisible() && !this.invisible.getBoolean()) {
            return false;
         }

         if (entity instanceof EntitySlime) {
            return false;
         }

         if (((EntityLivingBase)entity).deathTime > 1) {
            return false;
         }

         if (entity instanceof EntityArmorStand && !this.armorStand.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityAnimal && !this.animal.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityMob && !this.mob.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityPlayer && !this.player.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityVillager && !this.villager.getBoolean()) {
            return false;
         }

         if (entity.ticksExisted < 1) {
            return false;
         }

         if (entity instanceof EntityPlayer && mm.teams.isToggled() && mm.teams.getTeamMates().contains(entity)) {
            return false;
         }

         if (entity instanceof EntityPlayer && (entity.getName().equals("Â§aShop") || entity.getName().equals("SHOP") || entity.getName().equals("UPGRADES"))) {
            return false;
         }

         if (this.mode.getSelected().equals("Advanced")) {
            if (!mc.thePlayer.canEntityBeSeen(entity) && !this.throughWalls.getBoolean() && !this.smartAim.getBoolean()) {
               return false;
            }
         } else if (!mc.thePlayer.canEntityBeSeen(entity) && !this.throughWalls.getBoolean()) {
            return false;
         }

         if (entity.isDead) {
            return false;
         }

         if (entity instanceof EntityPlayer && mm.antiBot.isToggled() && AntiBot.bots.contains(entity)) {
            return false;
         }

         if (entity instanceof EntityPlayer && !mm.midClick.noFiends && MidClick.friends.contains(entity.getName())) {
            return false;
         }
      }

      return entity instanceof EntityLivingBase && entity != mc.thePlayer && (double)mc.thePlayer.getDistanceToEntity(entity) < this.preRange.getValue();
   }

   private double isBestTarget(Entity entity) {
      if (entity instanceof EntityLivingBase) {
         double distance = mc.thePlayer.getDistanceToEntity(entity);
         double health = ((EntityLivingBase)entity).getHealth();
         double hurtTime = 10.0;
         if (entity instanceof EntityPlayer) {
            hurtTime = ((EntityPlayer)entity).hurtTime;
         }

         return distance * 2.0 + health + hurtTime * 4.0;
      } else {
         return 1000.0;
      }
   }

   private double ultimateTarget(Entity entity) {
      if (!(entity instanceof EntityLivingBase)
              || (!RayTraceUtil.couldHit(entity, 1.0F, this.rots[0], this.rots[1], 180.0F, 180.0F) || this.range != 3.0) && this.range == 3.0) {
         return 1000.0;
      } else {
         double distance = mc.thePlayer.getDistanceToEntity(entity);
         double hurtTime = ((EntityLivingBase)entity).hurtTime * 6;
         return hurtTime + distance;
      }
   }

   private double fov(Entity entity) {
      if (entity instanceof EntityLivingBase) {
         float yaw = RotationUtil.getFovToTarget(
                 entity.posX, entity.posY, entity.posZ, Augustus.getInstance().getYawPitchHelper().realYaw, Augustus.getInstance().getYawPitchHelper().realPitch
         )[0];
         return Math.abs(yaw);
      } else {
         return 1000.0;
      }
   }
   @EventTarget
   public void onEvent3D(EventRender3D eventRender3D) {
      if (mm.line.isToggled() && mm.line.killAura.getBoolean()) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2848);
         GL11.glDisable(3553);
         GlStateManager.disableCull();
         GL11.glDepthMask(false);
         Vec3 vec31 = mc.thePlayer.getCustomLook(1.0F, this.rots[0], this.rots[1]);
         Vec3 vec32 = mc.thePlayer.getPositionEyes(1.0F).addVector(vec31.xCoord * 3.0, vec31.yCoord * 3.0, vec31.zCoord * 3.0);
         float x = (float)vec32.xCoord;
         float y = (float)vec32.yCoord;
         float z = (float)vec32.zCoord;
         this.positions.add(new double[]{(double)x, (double)y, (double)z, (double)System.currentTimeMillis()});
         this.positions.removeIf(values -> this.shouldRenderPoint(values[3]));
         GL11.glColor4f(
                 (float)mm.line.killAuraColor.getColor().getRed() / 255.0F,
                 (float)mm.line.killAuraColor.getColor().getGreen() / 255.0F,
                 (float)mm.line.killAuraColor.getColor().getBlue() / 255.0F,
                 (float)mm.line.killAuraColor.getColor().getAlpha() / 255.0F
         );
         GL11.glLineWidth((float)mm.line.killAuraLineWidth.getValue());
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldrenderer = tessellator.getWorldRenderer();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         worldrenderer.begin(3, DefaultVertexFormats.POSITION);
         double[] lastPosition = new double[]{-2.0, -1.0, -1.0};

         for(double[] position : this.positions) {
            if (!Arrays.equals(lastPosition, new double[]{-2.0, -1.0, -1.0}) && !Arrays.equals(lastPosition, position)) {
               worldrenderer.pos(
                               (double)((float)position[0]) - mc.getRenderManager().getRenderPosX(),
                               (double)((float)position[1]) - mc.getRenderManager().getRenderPosY(),
                               (double)((float)position[2]) - mc.getRenderManager().getRenderPosZ()
                       )
                       .endVertex();
            }

            lastPosition = position;
         }

         tessellator.draw();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDepthMask(true);
         GlStateManager.enableCull();
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDisable(2848);
      }
   }

   private boolean shouldRenderPoint(double time) {
      return Math.abs(time - (double)System.currentTimeMillis()) > mm.line.killAuraLineTime.getValue();
   }

   boolean isScaffoldToggled() {
      return /*mm.scaffoldWalk.isToggled() || mm.newScaffold.isToggled() || */mm.blockFly.isToggled();
   }
   public Entity findTarget(boolean allowSame, double range) {
      ArrayList<Entity> entities = new ArrayList<>();
      for(Entity entity : mc.theWorld.loadedEntityList) {
         if(entity instanceof EntityLivingBase && entity != mc.thePlayer) {
            if(canAttacked(entity, range)) {
               entities.add(entity);
            }
         }
      }

      if(entities.size() > 0) {
         switch(sortMode.getSelected()) {
            case "FOV":
               entities = mc.theWorld.loadedEntityList.stream().filter(this::canAttacked).sorted(Comparator.comparingDouble(this::fov)).collect(Collectors.toCollection(ArrayList::new));
               break;
            case "Health":
               entities = mc.theWorld
                       .loadedEntityList
                       .stream()
                       .filter(this::canAttacked)
                       .sorted(Comparator.comparingDouble(entityx -> (double)((EntityLivingBase)entityx).getHealth()))
                       .collect(Collectors.toCollection(ArrayList::new));
               break;
            case "Distance":
               entities = mc.theWorld
                       .loadedEntityList
                       .stream()
                       .filter(this::canAttacked)
                       .sorted(Comparator.comparingDouble(entityx -> (double)mc.thePlayer.getDistanceToEntity(entityx)))
                       .collect(Collectors.toCollection(ArrayList::new));
               break;
            case "Best":
               entities = mc.theWorld
                       .loadedEntityList
                       .stream()
                       .filter(this::canAttacked)
                       .sorted(Comparator.comparingDouble(this::isBestTarget))
                       .collect(Collectors.toCollection(ArrayList::new));
               break;
            case "UltimateSwitch":
               entities = mc.theWorld
                       .loadedEntityList
                       .stream()
                       .filter(this::canAttacked)
                       .sorted(Comparator.comparingDouble(this::ultimateTarget))
                       .collect(Collectors.toCollection(ArrayList::new));
         }
         try {
            if (!allowSame && entities.size() > 1 && entities.get(0) == target) {
               return entities.get(1);
            } else {
               return entities.get(0);
            }
         } catch (IndexOutOfBoundsException e) {
            return null;
         }
      }

      return null;
   }

   private boolean BlockRequirementMet() {
      boolean allowedBlock = false;
      if(!(mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword)) {
//	       mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("[Gugustus]" + "No Sword, Disallowed Block"));
         return false;
      }
      if(smartBlock.getBoolean()) {
         if(healthLower.getBoolean()) {
            if(target.getHealth() > mc.thePlayer.getHealth()) {
               allowedBlock = true;
            }
         }
         if(otherBlocking.getBoolean()) {
            if(((EntityPlayer)target).isBlocking()) {
               allowedBlock = true;
            }
         }
         if(gearDiff.getBoolean()) {
            double gearRatingLocal = 0, gearRatingOppo = 0;
            for(int i = 0; i < 4; i++) {
               if(mc.thePlayer.inventory.armorInventory[i] != null) {
                  gearRatingLocal += this.getDamageReduceAmount(mc.thePlayer.inventory.armorInventory[i]);
               }
            }
            for(int i = 0; i < 4; i++) {
               if(((EntityPlayer)target).inventory.armorInventory[i] != null) {
                  gearRatingOppo += this.getDamageReduceAmount(((EntityPlayer)target).inventory.armorInventory[i]);
               }
            }
            if(gearRatingOppo >= gearRatingLocal) {
               allowedBlock = true;
            }
         }
         if(health.getBoolean()) {
            if(mc.thePlayer.getHealth() < blockHealth.getValue()) {
               allowedBlock = true;
            }
         }
         if(rangeBlock.getBoolean()) {
            if(target.getDistanceSqToEntity(mc.thePlayer) <= rangeBlockValue.getValue()) {
               allowedBlock = true;
            }
         }
      }else {
         return true;
      }
      if(allowedBlock) {
//	       mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("[Gugustus]" + "Allowed Block"));
         return true;
      }else {
//	       mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("[Gugustus]" + "Disallowed Block"));
         return false;
      }
   }

   private double getDamageReduceAmount(ItemStack itemStack) {
      double damageReduceAmount = 0.0;
      if (itemStack.getItem() instanceof ItemArmor) {
         damageReduceAmount += (double)(
                 (float)((ItemArmor)itemStack.getItem()).damageReduceAmount
                         + (float)(
                         6
                                 + EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack)
                                 * EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, itemStack)
                 )
                         / 3.0F
         );
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, itemStack) / 11.0;
         damageReduceAmount += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.featherFalling.effectId, itemStack) / 11.0;
         if (((ItemArmor)itemStack.getItem()).armorType == 0 && ((ItemArmor)itemStack.getItem()).getArmorMaterial() == ItemArmor.ArmorMaterial.GOLD) {
            damageReduceAmount -= 0.01;
         }
      }

      return damageReduceAmount;
   }

   private boolean canAttacked(Entity entity, double range) {
      if (entity instanceof EntityLivingBase) {
         if (entity.isInvisible() && !this.invisible.getBoolean()) {
            return false;
         }

         if (entity instanceof EntitySlime) {
            return false;
         }

         if (((EntityLivingBase)entity).deathTime > 1) {
            return false;
         }

         if (entity instanceof EntityArmorStand && !this.armorStand.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityAnimal && !this.animal.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityMob && !this.mob.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityPlayer && !this.player.getBoolean()) {
            return false;
         }

         if (entity instanceof EntityVillager && !this.villager.getBoolean()) {
            return false;
         }

         if (entity.ticksExisted < 1) {
            return false;
         }

         if (entity instanceof EntityPlayer && mm.teams.isToggled() && mm.teams.getTeamMates().contains(entity)) {
            return false;
         }

         if (entity instanceof EntityPlayer && (entity.getName().equals("Â§aShop") || entity.getName().equals("SHOP") || entity.getName().equals("UPGRADES"))) {
            return false;
         }

         if (this.mode.getSelected().equals("Advanced")) {
            if (!mc.thePlayer.canEntityBeSeen(entity) && !this.throughWalls.getBoolean() && !this.smartAim.getBoolean()) {
               return false;
            }
         } else if (!mc.thePlayer.canEntityBeSeen(entity) && !this.throughWalls.getBoolean()) {
            return false;
         }

         if (entity.isDead) {
            return false;
         }

         if (entity instanceof EntityPlayer && mm.antiBot.isToggled() && AntiBot.bots.contains(entity)) {
            return false;
         }

         if (entity instanceof EntityPlayer && !mm.midClick.noFiends && MidClick.friends.contains(entity.getName())) {
            return false;
         }
      }

      return entity instanceof EntityLivingBase && entity != mc.thePlayer && (double)mc.thePlayer.getDistanceToEntity(entity) < range;
   }



   public static double randomDoubleInRange(double min, double max) {
      Random random = new Random();
      return random.nextDouble() * (max - min) + min;
   }

   public static long calculateClickDelay(int minCps, int maxCps, float minRandomValue, float maxRandomValue) {
      Random random = new Random();

      double baseDelay = randomDoubleInRange(1000.0 / minCps, 1000.0 / maxCps);

      double randomFactor = random.nextDouble() * (maxRandomValue - minRandomValue) + minRandomValue;

      long clickDelay = (long)(randomFactor * baseDelay) + random.nextInt(11) - 5;

      return clickDelay;
   }

   //FakeBlock
   @EventTarget
   public void onEventUpdate(EventUpdate eventUpdate) {
      if (target != null && !this.isScaffoldToggled() && mc.thePlayer.getDistanceToEntity(target) <= preRange.getValue()) {
         String selected = this.blockMode.getSelected();
         switch (selected) {
            case "Fake":
               ItemRenderer.fakeBlocking = true;
               break;
         }
      }
      if (target == null || mc.thePlayer.getDistanceToEntity(target) > preRange.getValue()) {
         ItemRenderer.fakeBlocking = false;
      }
   }

   private boolean scaffoldOFF() {
      return !mm.blockFly.isToggled();
   }

}

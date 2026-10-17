package net.augustus.modules.render;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import net.augustus.events.EventRender2D;
import net.augustus.events.EventRenderNameTags;
import net.augustus.font.rapeMaster.RapeMasterFont;
import net.augustus.font.testfontbase.FontUtil;
import net.augustus.modules.movement.Blink;
import net.augustus.utils.skid.robin.Colors;
import net.augustus.utils.skid.robin.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Timer;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

import net.augustus.events.EventRender3D;
import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.AntiBot;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.BooleansSetting;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.Setting;
import net.augustus.settings.StringValue;
import net.augustus.utils.RainbowUtil;
import net.augustus.utils.skid.idek.Esp2DUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.util.glu.GLU;

import static net.augustus.utils.ColorUtils.blendColors;

public class ESP extends Module {
   public final java.util.ArrayList<EntityLivingBase> livingBases = new java.util.ArrayList();
   private final RainbowUtil rainbowUtil = new RainbowUtil();
   public BooleanValue box = new BooleanValue(12, "Box", this, false);
   public BooleanValue esp2D = new BooleanValue(14879, "ESP2D", this, false);
   public BooleanValue fakeC = new BooleanValue(312, "FakeCorner", this, false);
   public BooleanValue f2D = new BooleanValue(122, "Fake2D", this, false);
   public BooleanValue vanilla = new BooleanValue(12218, "Vanilla", this, false);
   public BooleanValue other2D = new BooleanValue(1225, "Other2D", this, false);
   public BooleanValue hase = new BooleanValue(1192, "Hase", this, false);
   public BooleanValue healthLine = new BooleanValue(1234, "HealthBar", this, false);
   public BooleanValue custom = new BooleanValue(17448, "Custom", this, false);
   public BooleansSetting mode;
   public BooleanValue armor;
   public BooleanValue health;
   public BooleanValue name;
   public BooleanValue cbox;
   public final DoubleValue cLineWidth;
   public ColorSetting color;
   public ColorSetting outlineColor;
   public BooleanValue rainbow;
   public DoubleValue rainbowSpeed;
   public DoubleValue rainbowAlpha;
   public BooleanValue teamColor;
   public BooleanValue otherColorOnHit;
   public ColorSetting hitColor;
   public BooleanValue player;
   public BooleanValue mob;
   public BooleanValue animal;
   public BooleanValue invisible;
   public DoubleValue lineWidth;
   public BooleansSetting entities;
   private final DecimalFormat decimalFormat;
   private static final FloatBuffer modelView = GLAllocation.createDirectFloatBuffer(16);
   private static final FloatBuffer projection = GLAllocation.createDirectFloatBuffer(16);
   private static final IntBuffer viewport = GLAllocation.createDirectIntBuffer(16);
   private final List<Vec3> positions;

   public ESP() {
      super("ESP", new Color(47, 134, 124, 255), Categorys.RENDER);
      this.mode = new BooleansSetting(12488, "Mode", this, new Setting[]{this.box, this.esp2D, this.fakeC, this.f2D, this.vanilla, this.other2D, this.hase, this.healthLine, this.custom});
      this.armor = new BooleanValue(4717, "Armor", this, false);
      this.health = new BooleanValue(17555, "Health", this, false);
      this.name = new BooleanValue(11111, "Name", this, false);
      this.cbox = new BooleanValue(123698, "Box", this, false);
      this.cLineWidth = new DoubleValue(12236, "BoxWidth", this, 0.5, 0.1, 1.0, 1);
      this.color = new ColorSetting(9617, "Color", this, new Color(21, 121, 230, 65));
      this.outlineColor = new ColorSetting(4135, "Color", this, new Color(21, 121, 230, 65));
      this.rainbow = new BooleanValue(11208, "Rainbow", this, false);
      this.rainbowSpeed = new DoubleValue(2157, "RainbowSpeed", this, 55.0, 0.0, 1000.0, 0);
      this.rainbowAlpha = new DoubleValue(7473, "RainbowAlpha", this, 80.0, 0.0, 255.0, 0);
      this.teamColor = new BooleanValue(13817, "TeamColor", this, true);
      this.otherColorOnHit = new BooleanValue(5259, "HitColor", this, true);
      this.hitColor = new ColorSetting(14104, "HitColor", this, new Color(255, 0, 0));
      this.player = new BooleanValue(1039, "Player", this, true);
      this.mob = new BooleanValue(14550, "Mob", this, true);
      this.animal = new BooleanValue(9650, "Animal", this, false);
      this.invisible = new BooleanValue(11541, "Invisible", this, false);
      this.lineWidth = new DoubleValue(9781, "LineWidth", this, 6.0, 0.0, 15.0, 0);
      this.entities = new BooleansSetting(1678, "Entities", this, new Setting[]{this.player, this.mob, this.animal, this.invisible});
      this.decimalFormat = new DecimalFormat("0.0#", new DecimalFormatSymbols(Locale.ENGLISH));
      this.positions = new ArrayList();
   }

   @EventTarget
   public void onEventTick(EventTick eventTick) {
      if (mc.theWorld != null) {
         this.livingBases.clear();
         if (!this.vanilla.getBoolean()) {
            Iterator var2 = mc.theWorld.loadedEntityList.iterator();

            while(var2.hasNext()) {
               Object object = var2.next();
               if (object instanceof EntityLivingBase) {
                  EntityLivingBase entity = (EntityLivingBase)object;
                  if (entity.isInvisible()) {
                     if (this.invisible.getBoolean()) {
                        if (entity instanceof EntityPlayer && this.player.getBoolean() && mc.thePlayer != entity) {
                           if (mm.antiBot.isToggled()) {
                              if (!AntiBot.isServerBot((EntityPlayer)entity)) {
                                 this.livingBases.add(entity);
                              }
                           } else {
                              this.livingBases.add(entity);
                           }
                        }

                        if (entity instanceof EntityMob && this.mob.getBoolean()) {
                           this.livingBases.add(entity);
                        }

                        if (entity instanceof EntityAnimal && this.animal.getBoolean()) {
                           this.livingBases.add(entity);
                        }
                     }
                  } else {
                     if (entity instanceof EntityPlayer && this.player.getBoolean() && mc.thePlayer != entity) {
                        if (mm.antiBot.isToggled()) {
                           if (!AntiBot.isServerBot((EntityPlayer)entity)) {
                              this.livingBases.add(entity);
                           }
                        } else {
                           this.livingBases.add(entity);
                        }
                     }

                     if (entity instanceof EntityMob && this.mob.getBoolean()) {
                        this.livingBases.add(entity);
                     }

                     if (entity instanceof EntityAnimal && this.animal.getBoolean()) {
                        this.livingBases.add(entity);
                     }
                  }
               }
            }
         }
      }

   }

   @EventTarget
   public void onRenderNameTag(EventRenderNameTags e) {
      if (Boolean.valueOf(this.name.getBoolean()) && e.getTarget() instanceof EntityPlayer) {
         e.setCanceled(true);
      }

   }

   @EventTarget
   public void onEventRender2D(EventRender2D eventRender2D) {
      if (this.custom.getBoolean()) {
         ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
         GlStateManager.pushMatrix();
         double twoScale = (double)sr.getScaleFactor() / Math.pow((double)sr.getScaleFactor(), 2.0);
         GlStateManager.scale(twoScale, twoScale, twoScale);
         Iterator var5 = getLoadedPlayers().iterator();

         while(true) {
            EntityPlayer entity;
            do {
               do {
                  if (!var5.hasNext()) {
                     GlStateManager.popMatrix();
                     return;
                  }

                  entity = (EntityPlayer)var5.next();
               } while(!this.isValid(entity));
            } while(!net.augustus.utils.skid.robin.RenderUtil.isInViewFrustrum(entity));

            this.updatePositions(entity);
            int maxLeft = Integer.MAX_VALUE;
            int maxRight = Integer.MIN_VALUE;
            int maxBottom = Integer.MIN_VALUE;
            int maxTop = Integer.MAX_VALUE;
            Iterator<Vec3> iterator2 = this.positions.iterator();
            boolean canEntityBeSeen = false;

            while(iterator2.hasNext()) {
               Vec3 screenPosition = WorldToScreen((Vec3)iterator2.next());
               if (screenPosition != null && screenPosition.zCoord >= 0.0 && screenPosition.zCoord < 1.0) {
                  maxLeft = (int)Math.min(screenPosition.xCoord, (double)maxLeft);
                  maxRight = (int)Math.max(screenPosition.xCoord, (double)maxRight);
                  maxBottom = (int)Math.max(screenPosition.yCoord, (double)maxBottom);
                  maxTop = (int)Math.min(screenPosition.yCoord, (double)maxTop);
                  canEntityBeSeen = true;
               }
            }

            if (canEntityBeSeen) {
               if (Boolean.valueOf(this.health.getBoolean())) {
                  this.drawHealth(entity, (float)maxLeft, (float)maxTop, (float)maxBottom);
               }

               if (Boolean.valueOf(this.armor.getBoolean())) {
                  this.drawArmor(entity, (float)maxTop, (float)maxRight, (float)maxBottom);
               }

               if (Boolean.valueOf(this.cbox.getBoolean())) {
                  this.drawBox(maxLeft, maxTop, maxRight, maxBottom);
               }

               if (!mm.nameTags.getState() && Boolean.valueOf(this.name.getBoolean())) {
                  this.drawName(entity, maxLeft, maxTop, maxRight);
               }
            }
         }
      }
   }

   @EventTarget
   public void onEventRender3D(EventRender3D eventRender3D) {
      if (this.custom.getBoolean()) {
         Iterator var2 = mc.theWorld.loadedEntityList.iterator();

         label63:
         while(true) {
            Entity entity;
            do {
               if (!var2.hasNext()) {
                  break label63;
               }

               entity = (Entity)var2.next();
            } while(!(entity instanceof EntityPlayer) && !this.isValid(entity));

            updateView();
         }
      }

      if (this.rainbow.getBoolean()) {
         this.rainbowUtil.updateRainbow(this.rainbowSpeed.getValue() == 1000.0 ? (float)(this.rainbowSpeed.getValue() * 9.999999747378752E-6) : (float)(this.rainbowSpeed.getValue() * 9.999999974752427E-7), (int)this.rainbowAlpha.getValue());
      }

      if (!this.livingBases.isEmpty()) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GlStateManager.disableCull();
         GL11.glDepthMask(false);
         float red = this.rainbow.getBoolean() ? (float)this.rainbowUtil.getColor().getRed() / 255.0F : (float)this.color.getColor().getRed() / 255.0F;
         float green = this.rainbow.getBoolean() ? (float)this.rainbowUtil.getColor().getGreen() / 255.0F : (float)this.color.getColor().getGreen() / 255.0F;
         float blue = this.rainbow.getBoolean() ? (float)this.rainbowUtil.getColor().getBlue() / 255.0F : (float)this.color.getColor().getBlue() / 255.0F;
         float alpha = this.rainbow.getBoolean() ? (float)this.rainbowUtil.getColor().getAlpha() / 255.0F : (float)this.color.getColor().getAlpha() / 255.0F;
         Iterator var6 = this.livingBases.iterator();

         while(var6.hasNext()) {
            EntityLivingBase livingBase = (EntityLivingBase)var6.next();
            this.render(livingBase, red, green, blue, alpha);
         }

         GL11.glDepthMask(true);
         GlStateManager.enableCull();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDisable(2848);
      }

   }

   private void render(EntityLivingBase entity, float red, float green, float blue, float alpha) {
      float lineWidth = (float)this.lineWidth.getValue() / 2.0F;
      int i = 16777215;
      if (this.teamColor.getBoolean() && entity instanceof EntityPlayer) {
         ScorePlayerTeam scoreplayerteam = (ScorePlayerTeam)entity.getTeam();
         if (scoreplayerteam != null) {
            String s = FontRenderer.getFormatFromString(scoreplayerteam.getColorPrefix());
            if (s.length() >= 2) {
               i = mc.fontRendererObj.getColorCode(s.charAt(1));
            }
         }

         red = (float)(i >> 16 & 255) / 255.0F;
         green = (float)(i >> 8 & 255) / 255.0F;
         blue = (float)(i & 255) / 255.0F;
      }

      if (entity.hurtTime > 0 && this.otherColorOnHit.getBoolean()) {
         red = (float)this.hitColor.getColor().getRed() / 255.0F;
         green = (float)this.hitColor.getColor().getGreen() / 255.0F;
         blue = (float)this.hitColor.getColor().getBlue() / 255.0F;
      }

      if (mc.thePlayer.getDistanceToEntity(entity) > 1.0F) {
         double d0 = (double)(1.0F - mc.thePlayer.getDistanceToEntity(entity) / 20.0F);
         if (d0 < 0.3) {
            d0 = 0.3;
         }

         lineWidth = (float)((double)lineWidth * d0);
      }

      Color other2dcolor = new Color(red, green, blue, alpha);
      if (this.healthLine.getBoolean()) {
         float r = entity.getHealth() / entity.getMaxHealth();
         GL11.glPushMatrix();
         RenderManager renderManager = mc.getRenderManager();
         Timer timer = mc.timer;
         GL11.glTranslated(entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)timer.renderPartialTicks - renderManager.renderPosX, entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)timer.renderPartialTicks - renderManager.renderPosY - 0.2, entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)timer.renderPartialTicks - renderManager.renderPosZ);
         GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
         GL11.glScalef(0.03F, 0.03F, 0.03F);
         Gui.drawRect(21, -1, 26, 75, Color.black.getRGB());
         Gui.drawRect(22, (int)(74.0F * r), 25, 74, Color.darkGray.getRGB());
         Gui.drawRect(22, 0, 25, (int)(74.0F * r), mix(-65536, -16711936, (double)mc.thePlayer.getMaxHealth(), mc.thePlayer.getHealth() < 0.0F ? (double)mc.thePlayer.getMaxHealth() : (double)mc.thePlayer.getHealth()));
         GL11.glBlendFunc(770, 771);

         GlStateManager.resetColor();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      double z;
      double x;
      double y;
      if (this.hase.getBoolean() && !entity.isDead && entity != mc.thePlayer && Esp2DUtil.isInViewFrustrum(entity)) {
         x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
         y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY;
         z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
         GL11.glPushMatrix();
         GL11.glTranslated(x, y - 0.2, z);
         GlStateManager.disableDepth();
         GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
         float width = 1.1F;
         float height = 2.2F;
         Esp2DUtil.drawImage(new ResourceLocation("client   /IchHaseDich.png"), 1, 2, -2, -2);
         GlStateManager.enableDepth();
         GL11.glPopMatrix();
      }

      if (this.box.getBoolean()) {
         net.augustus.utils.RenderUtil.drawEntityESP(entity, red, green, blue, alpha, 1.0F, lineWidth);
      }

      if (this.fakeC.getBoolean()) {
         net.augustus.utils.RenderUtil.drawCornerESP(entity, red, green, blue);
      }

      if (this.f2D.getBoolean()) {
         net.augustus.utils.RenderUtil.drawFake2DESP(entity, red, green, blue);
      }

      if (this.other2D.getBoolean()) {
         x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosX;
         y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosY;
         z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)mc.timer.renderPartialTicks - mc.getRenderManager().renderPosZ;
         GL11.glPushMatrix();
         GL11.glTranslated(x, y - 0.2, z);
         GL11.glScalef(0.03F, 0.03F, 0.03F);
         GL11.glRotated((double)(-mc.getRenderManager().playerViewY), 0.0, 1.0, 0.0);
         GlStateManager.disableDepth();
         Gui.drawRect(-20, -1, -26, 75, Color.BLACK.hashCode());
         Gui.drawRect(-21, 0, -25, 74, other2dcolor.getRGB());
         Gui.drawRect(20, -1, 26, 75, Color.BLACK.hashCode());
         Gui.drawRect(21, 0, 25, 74, other2dcolor.getRGB());
         Gui.drawRect(-20, -1, 21, 5, Color.BLACK.hashCode());
         Gui.drawRect(-21, 0, 24, 4, other2dcolor.getRGB());
         Gui.drawRect(-20, 70, 21, 75, Color.BLACK.hashCode());
         Gui.drawRect(-21, 71, 25, 74, other2dcolor.getRGB());
         GlStateManager.enableDepth();
         GL11.glPopMatrix();
      }

   }

   public static Color getHealthColor(float health, float maxHealth) {
      float[] fractions = new float[]{0.0F, 0.5F, 1.0F};
      Color[] colors = new Color[]{new Color(108, 0, 0), new Color(255, 51, 0), Color.GREEN};
      float progress = health / maxHealth;
      return blendColors(fractions, colors, progress).brighter();
   }

   public boolean canRender(EntityLivingBase entity) {
      if (entity.isInvisible()) {
         if (!this.invisible.getBoolean()) {
            return false;
         } else if (entity instanceof EntityPlayer && this.player.getBoolean() && mc.thePlayer != entity) {
            return true;
         } else if (entity instanceof EntityMob && this.mob.getBoolean()) {
            return true;
         } else {
            return entity instanceof EntityAnimal && this.animal.getBoolean();
         }
      } else if (entity instanceof EntityPlayer && this.player.getBoolean() && mc.thePlayer != entity) {
         return true;
      } else if (entity instanceof EntityMob && this.mob.getBoolean()) {
         return true;
      } else {
         return entity instanceof EntityAnimal && this.animal.getBoolean();
      }
   }

   private void drawName(Entity e, int left, int top, int right) {
      EntityPlayer ent = (EntityPlayer)e;
      String renderName = ent.getName();
      RapeMasterFont font = FontUtil.rArial18;
      float meme2 = (float)((double)(right - left) / 2.0 - (double)font.getStringWidth(renderName));
      GlStateManager.pushMatrix();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      font.drawStringWithShadow(renderName, ((float)left + meme2) / 2.0F, ((float)top - (float)font.getStringWidth(renderName) / 1.5F * 2.0F) / 2.0F - 4.0F, this.getColor(ent));
      GlStateManager.popMatrix();
   }

   public static List<EntityPlayer> getLoadedPlayers() {
      return mc.theWorld.playerEntities;
   }

   private void drawBox(int left, int top, int right, int bottom) {
      RenderUtil.drawRectBordered((double)left + 0.5, (double)top + 0.5, (double)right - 0.5, (double)bottom - 0.5, 1.0, Colors.getColor(0, 0, 0, 0), Colors.WHITE);
      RenderUtil.drawRectBordered((double)left - 0.5, (double)top - 0.5, (double)right + 0.5, (double)bottom + 0.5, 1.0, Colors.getColor(0, 0), Colors.getColor(0));
      RenderUtil.drawRectBordered((double)left + 1.5, (double)top + 1.5, (double)right - 1.5, (double)bottom - 1.5, 1.0, Colors.getColor(0, 0), Colors.getColor(0));
   }

   private void drawArmor(EntityLivingBase entityLivingBase, float top, float right, float bottom) {
      float height = bottom + 1.0F - top;
      float currentArmor = (float)entityLivingBase.getTotalArmorValue();
      float armorPercent = currentArmor / 20.0F;
      float MOVE = 2.0F;
      boolean line = true;
      RenderUtil.drawESPRect(right + 2.0F + 1.0F + 2.0F, top - 2.0F, right + 1.0F - 1.0F + 2.0F, bottom + 1.0F, (new Color(25, 25, 25, 150)).getRGB());
      RenderUtil.drawESPRect(right + 3.0F + 2.0F, top + height * (1.0F - armorPercent) - 1.0F, right + 1.0F + 2.0F, bottom, (new Color(78, 206, 229)).getRGB());
      RenderUtil.drawESPRect(right + 3.0F + 2.0F + 1.0F, bottom + 1.0F, right + 3.0F + 2.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(right + 1.0F + 2.0F, bottom + 1.0F, right + 1.0F + 2.0F - 1.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(right + 1.0F + 2.0F, top - 1.0F, right + 3.0F + 2.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(right + 1.0F + 2.0F, bottom + 1.0F, right + 3.0F + 2.0F, bottom, (new Color(0, 0, 0, 255)).getRGB());
   }

   private void drawHealth(EntityLivingBase entityLivingBase, float left, float top, float bottom) {
      float height = bottom + 1.0F - top;
      float currentHealth = entityLivingBase.getHealth();
      float maxHealth = entityLivingBase.getMaxHealth();
      float healthPercent = currentHealth / maxHealth;
      float MOVE = 2.0F;
      boolean line = true;
      String healthStr = "�f" + this.decimalFormat.format((double)currentHealth) + "";
      float bottom2 = top + height * (1.0F - healthPercent) - 1.0F;
      float health = entityLivingBase.getHealth();
      float[] fractions = new float[]{0.0F, 0.5F, 1.0F};
      Color[] colors = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
      float progress = health / entityLivingBase.getMaxHealth();
      Color customColor = health >= 0.0F ? Colors.blendColors(fractions, colors, progress).brighter() : Color.RED;
      mc.fontRendererObj.drawStringWithShadow(healthStr, left - 3.0F - 2.0F - (float)mc.fontRendererObj.getStringWidth(healthStr), bottom2, -1);
      RenderUtil.drawESPRect(left - 3.0F - 2.0F, bottom, left - 1.0F - 2.0F, top - 1.0F, (new Color(25, 25, 25, 150)).getRGB());
      RenderUtil.drawESPRect(left - 3.0F - 2.0F, bottom, left - 1.0F - 2.0F, bottom2, customColor.getRGB());
      RenderUtil.drawESPRect(left - 3.0F - 2.0F, bottom + 1.0F, left - 3.0F - 2.0F - 1.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(left - 1.0F - 2.0F + 1.0F, bottom + 1.0F, left - 1.0F - 2.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(left - 3.0F - 2.0F, top - 1.0F, left - 1.0F - 2.0F, top - 2.0F, (new Color(0, 0, 0, 255)).getRGB());
      RenderUtil.drawESPRect(left - 3.0F - 2.0F, bottom + 1.0F, left - 1.0F - 2.0F, bottom, (new Color(0, 0, 0, 255)).getRGB());
   }

   private int getColor(EntityLivingBase ent) {
      if (AntiBot.isServerBot(ent)) {
         return (new Color(255, 0, 0)).getRGB();
      } else {
         return !mm.teams.getTeamMates().contains(ent) && !(ent instanceof EntityPlayerSP) ? (new Color(255, 0, 0)).getRGB() : (new Color(0, 255, 0)).getRGB();
      }
   }

   private static Vec3 WorldToScreen(Vec3 position) {
      FloatBuffer screenPositions = BufferUtils.createFloatBuffer(3);
      boolean result = GLU.gluProject((float)position.xCoord, (float)position.yCoord, (float)position.zCoord, modelView, projection, viewport, screenPositions);
      return result ? new Vec3((double)screenPositions.get(0), (double)((float) Display.getHeight() - screenPositions.get(1)), (double)screenPositions.get(2)) : null;
   }

   public void updatePositions(Entity entity) {
      this.positions.clear();
      Vec3 position = getEntityRenderPosition(entity);
      double x2 = position.xCoord - entity.posX;
      double y2 = position.yCoord - entity.posY;
      double z = position.zCoord - entity.posZ;
      double height = entity instanceof EntityItem ? 0.5 : (double)entity.height + 0.1;
      double width = entity instanceof EntityItem ? 0.25 : Double.valueOf(this.cLineWidth.getValue());
      AxisAlignedBB aabb = new AxisAlignedBB(entity.posX - width + x2, entity.posY + y2, entity.posZ - width + z, entity.posX + width + x2, entity.posY + height + y2, entity.posZ + width + z);
      this.positions.add(new Vec3(aabb.minX, aabb.minY, aabb.minZ));
      this.positions.add(new Vec3(aabb.minX, aabb.minY, aabb.maxZ));
      this.positions.add(new Vec3(aabb.minX, aabb.maxY, aabb.minZ));
      this.positions.add(new Vec3(aabb.minX, aabb.maxY, aabb.maxZ));
      this.positions.add(new Vec3(aabb.maxX, aabb.minY, aabb.minZ));
      this.positions.add(new Vec3(aabb.maxX, aabb.minY, aabb.maxZ));
      this.positions.add(new Vec3(aabb.maxX, aabb.maxY, aabb.minZ));
      this.positions.add(new Vec3(aabb.maxX, aabb.maxY, aabb.maxZ));
   }

   private static Vec3 getEntityRenderPosition(Entity entity) {
      return new Vec3(getEntityRenderX(entity), getEntityRenderY(entity), getEntityRenderZ(entity));
   }

   private static double getEntityRenderX(Entity entity) {
      return entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - Minecraft.getMinecraft().getRenderManager().renderPosX;
   }

   private static double getEntityRenderY(Entity entity) {
      return entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - Minecraft.getMinecraft().getRenderManager().renderPosY;
   }

   private static double getEntityRenderZ(Entity entity) {
      return entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - Minecraft.getMinecraft().getRenderManager().renderPosZ;
   }

   private boolean isValid(Entity entity) {
      Blink blink = mm.blink;
      if (entity == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) {
         return false;
      } else if (entity.isInvisible()) {
         return false;
      } else if (entity instanceof EntityArmorStand) {
         return false;
      } else {
         return blink.getState() ? true : entity instanceof EntityPlayer;
      }
   }

   private static void updateView() {
      GL11.glGetFloat(2982, modelView);
      GL11.glGetFloat(2983, projection);
      GL11.glGetInteger(2978, viewport);
   }

   public static int mix(int c1, int c2, double size, double max) {
      int f3 = c1 >> 24 & 255;
      int f4 = c1 >> 24 & 255;
      Color col1 = new Color(c1);
      Color col2 = new Color(c2);
      int diffR = (int)((double)col1.getRed() - (double)(col1.getRed() - col2.getRed()) / max * size);
      int diffG = (int)((double)col1.getGreen() - (double)(col1.getGreen() - col2.getGreen()) / max * size);
      int diffB = (int)((double)col1.getBlue() - (double)(col1.getBlue() - col2.getBlue()) / max * size);
      if (diffR > 255) {
         diffR = 255;
      }

      if (diffR < 0) {
         diffR = 0;
      }

      if (diffG > 255) {
         diffG = 255;
      }

      if (diffG < 0) {
         diffG = 0;
      }

      if (diffB > 255) {
         diffB = 255;
      }

      if (diffB < 0) {
         diffB = 0;
      }

      return (new Color(diffR, diffG, diffB)).getRGB();
   }

   public RainbowUtil getRainbowUtil() {
      return this.rainbowUtil;
   }
}

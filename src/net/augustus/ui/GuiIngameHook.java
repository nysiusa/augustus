package net.augustus.ui;

import static net.augustus.utils.interfaces.MC.mc;
import static net.minecraft.server.management.BanEntry.dateFormat;
import static net.minecraft.util.EnumChatFormatting.GRAY;
import static net.minecraft.util.EnumChatFormatting.WHITE;

import java.awt.Color;
import java.awt.Font;
import java.text.DateFormat;
import java.util.Date;
import java.util.GregorianCalendar;

import org.lwjgl.opengl.GL11;

import com.sun.javafx.geom.Vec2d;

import net.augustus.Augustus;
import net.augustus.font.CustomFontUtil;
import net.augustus.font.UnicodeFontRenderer;
import net.augustus.font.testfontbase.FontUtil;
import net.augustus.modules.combat.KillAura;
import net.augustus.notify.xenza.NotificationsManager;
import net.augustus.utils.GuiUtils;
import net.augustus.utils.PlayerUtil;
import net.augustus.utils.RainbowUtil;
import net.augustus.utils.RenderUtil;
import net.augustus.utils.ResourceUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.interfaces.MM;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.augustus.utils.skid.lorious.BlurUtil;
import net.augustus.utils.skid.lorious.ColorUtils;
import net.augustus.utils.skid.lorious.RectUtils;
import net.augustus.utils.skid.lorious.anims.Easings;
import net.minecraft.client.renderer.RenderHelper;
import net.augustus.utils.skid.ohare.font.Fonts;

public class GuiIngameHook extends GuiIngame implements MM, MC {
   private final boolean leftSide = false;
   private final int lastWidth = 0;
   private float yAdd = 0.0F;
   public static float lastArrayListY;
   private final RainbowUtil rainbowUtil = new RainbowUtil();
   public static CustomFontUtil customFont;
   private ResourceLocation augustusResourceLocation = null;
   private ResourceLocation amogusResourceLocation = null;
   private static UnicodeFontRenderer ryuFontRenderer;
   private static UnicodeFontRenderer oldFontRenderer;
   private static UnicodeFontRenderer vegaFontRenderer;
   public float alpha = 4.0F;
   public float rectSize = 1.0F;
   public float saturationDelay = 1F;
   public boolean underLine = true;
   private ResourceLocation iconResourceLocation = null;

   static {
      try {
         ryuFontRenderer = new UnicodeFontRenderer(Font.createFont(0, GuiIngameHook.class.getResourceAsStream("/ressources/psr.ttf")).deriveFont(20F));
      } catch (Exception e) {
         e.printStackTrace();
      }
      try {
         oldFontRenderer = new UnicodeFontRenderer(Font.createFont(0, GuiIngameHook.class.getResourceAsStream("/ressources/Comfortaa-Bold.ttf")).deriveFont(56F));
      } catch (Exception e) {
         e.printStackTrace();
      }
      try {
         vegaFontRenderer = new UnicodeFontRenderer(Font.createFont(0, GuiIngameHook.class.getResourceAsStream("/ressources/roboto.ttf")).deriveFont(18F));
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   private int yOff;


   public static Color getChroma() {
      Color color = new Color(Color.HSBtoRGB(((float)System.nanoTime() + -0.0F) / 2.0F / 1.0E9F, 1.0F, 1.0F));
      return new Color(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }
   public GuiIngameHook(Minecraft client) {
      super(client);
      augustusResourceLocation = ResourceUtil.loadResourceLocation("pictures/augustus.png", "augustus");
      amogusResourceLocation = ResourceUtil.loadResourceLocation("pictures/amogus.png", "amogus");
      customFont = new CustomFontUtil("Verdana", 16);
   }

   public void renderNotifcations() {
	   switch(mm.notifications.mode.getSelected().toLowerCase()) {
		   case "xenza": {
		       net.augustus.notify.xenza.NotificationsManager.renderNotifications();
		       net.augustus.notify.xenza.NotificationsManager.update();
		       break;
		   }
		   case "ryder": {
		       net.augustus.notify.ryder.NotificationsManager.renderNotifications();
		       net.augustus.notify.ryder.NotificationsManager.update();
		       break;
		   }
	   }
   }
   
   @Override
   public void renderGameOverlay(float partialTicks) {
      super.renderGameOverlay(partialTicks);
      ScaledResolution sr = new ScaledResolution(mc);
      if (mm.notifications.isToggled()) {
    	  renderNotifcations();
      }
      if (mm.arrayList.isToggled()) {
         String arrayMode = mm.arrayList.mode.getSelected();
         if (arrayMode != null && arrayMode.equalsIgnoreCase("Myau")) {
            renderMyauArrayList();
         } else {
            mm.arrayList.renderArrayList();
         }
      }

      if (mm.hud.isToggled()) {
         if(mm.hud.targethud.getBoolean()) {
            drawTargetHud();
         }
         hud();
      } else {
         yAdd = 0.0F;
      }

      if (mm.hud.isToggled() && mm.hud.armor.getBoolean()) {
          drawArmorHud();
       }
      if (mm.keyStrokes.isToggled()) {
    	    mm.keyStrokes.render();
    	}
      if (mm.DynamicIsland.isToggled()) {
          mm.DynamicIsland.render();
       }
       if (mm.BreakProgress.isToggled()) {
          mm.BreakProgress.render();
       }
       if(mm.hud.blockdisplay.getBoolean()) {
    	   if (mm.blockFly.isToggled()) {
    	        this.drawBlockDisplay();
    	    }
    	}
    }

   @Override
   public void updateTick() {
      super.updateTick();
      if (mm.arrayList.isToggled()) {
      }
   }

   private void hud() {
      ScaledResolution sr = new ScaledResolution(mc);
      String var2 = mm.hud.mode.getSelected();
      switch(var2) {
         case "CSGO": {
            switch (mm.hud.side.getSelected()) {
               case "Left": {
                  Augustus.getInstance().getLoriousFontService().getArialbold24().drawString("X", 5D, 5D, Color.BLACK.getRGB(), true, Color.BLUE, Color.GREEN);
                  //oldFontRenderer.drawString("ENZA", 5.0F + oldFontRenderer.getStringWidth("X"), 5.0F, -1);
                  break;
               }
               case "Right":
                  oldFontRenderer.drawString("X", sr.getScaledWidth() - 5.0F - oldFontRenderer.getStringWidth("XENZA"), 5.0F, getChroma().getRGB());
                  oldFontRenderer.drawString("ENZA", sr.getScaledWidth() - 5.0F - oldFontRenderer.getStringWidth("ENZA"), 5.0F, -1);
                  break;
            }
            break;
         }
         case "Old": {
            String var11 = mm.hud.side.getSelected();
            switch (var11) {
               case "Left": {
                  oldFontRenderer.drawString("X", 5.0F, 5.0F, getChroma().getRGB());
                  oldFontRenderer.drawString("ENZA", 5.0F + oldFontRenderer.getStringWidth("X"), 5.0F, -1);
                  break;
               }
               case "Right":
                  oldFontRenderer.drawString("X", sr.getScaledWidth() - 5.0F - oldFontRenderer.getStringWidth("XENZA"), 5.0F, getChroma().getRGB());
                  oldFontRenderer.drawString("ENZA", sr.getScaledWidth() - 5.0F - oldFontRenderer.getStringWidth("ENZA"), 5.0F, -1);
                  break;
            }
            break;
         }
         case "Gugustus":
            long j = Minecraft.getSystemTime();
            int x = 2;
            int pos = 0;
            String clientName = "G" + "ugustus.github.io";
            for (int i = 0; i < clientName.length(); i++) {
               mc.fontRendererObj.drawString(String.valueOf(clientName.charAt(i)), x, 4.5F, mm.hud.getArrayDynamic(j, 255), true);
               x += mc.fontRendererObj.getCharWidth(clientName.charAt(i)) ;
               j -= 300;
            }
            if (this.mm.hud.gugustus_Time.getBoolean()) {
               mc.fontRendererObj.drawStringWithShadow(GRAY + "(" + WHITE + dateFormat.format(new Date()) + GRAY + ")", x + 2, 4.5F, -1);
            }
            break;
         case "Ryu": {

            String name = "Ryu  ";
            float width = (float)getFontRenderer().getStringWidth(name);
            yAdd = (float)(getFontRenderer().FONT_HEIGHT + 1);
            String var11 = mm.hud.side.getSelected();
            switch(var11) {
               case "Left":
                  width = (float)ryuFontRenderer.getStringWidth(name);
                  ryuFontRenderer.drawStringWithShadow(name, 1.0F, 1.0F, mm.hud.color.getColor().getRGB());
                  ryuFontRenderer.drawStringWithShadow("# ", width, 1.0F, new Color(162, 162, 162 ,200).getRGB());
                  //System.out.println(getFontRenderer().FONT_HEIGHT);
                  ryuFontRenderer.drawStringWithShadow(Minecraft.getDebugFPS() + "fps", width + ryuFontRenderer.getStringWidth("# "), 1.0F, Color.white.getRGB());
                  break;
               case "Right":
                  PlayerUtil.sendChat("Ryu == Left");
                  mm.hud.side.setString("Left");
            }
            break;
         }
         case "Other":
            GL11.glPushMatrix();
            GL11.glScaled(1.5, 1.5, 0.0);
            yAdd = (float)((int)((double)((float)getFontRenderer().FONT_HEIGHT * 1.75F + 4.0F + 1.0F) * 1.5));
            String var13 = mm.hud.side.getSelected();
            switch(var13) {
               case "Left":
                  if (mm.hud.backGround.getBoolean()) {
                     drawRect(
                        0,
                        0,
                        (int)((float)getFontRenderer().getStringWidth("X") * 1.75F + (float)getFontRenderer().getStringWidth("enza") + 4.0F),
                        (int)((float)getFontRenderer().FONT_HEIGHT * 1.75F + 3.0F),
                        mm.hud.backGroundColor.getColor().getRGB()
                     );
                  }

                  GL11.glPushMatrix();
                  GL11.glScaled(1.75, 1.75, 0.0);
                  getFontRenderer().drawString("X", 1.0F, 1.0F, mm.hud.color.getColor().getRGB(), true, 0.5F);
                  GL11.glScaled(1.0, 1.0, 0.0);
                  GL11.glPopMatrix();
                  getFontRenderer()
                     .drawString(
                        "enza",
                        (float)getFontRenderer().getStringWidth("X") * 1.75F + 2.0F,
                        (float)(2 + getFontRenderer().FONT_HEIGHT) - 4.0F,
                        mm.hud.color.getColor().getRGB(),
                        true,
                        0.5F
                     );
                  break;
               case "Right":
                  if (mm.hud.backGround.getBoolean()) {
                     drawRect(
                        (int)(
                           (float)sr.getScaledWidth() / 1.5F
                              - (float)(
                                 (int)(
                                    (float)getFontRenderer().getStringWidth("X") * 1.75F + (float)getFontRenderer().getStringWidth("enza") + 4.0F
                                 )
                              )
                        ),
                        0,
                        (int)((float)sr.getScaledWidth() / 1.5F) + 1,
                        (int)((float)getFontRenderer().FONT_HEIGHT * 1.75F + 3.0F),
                        mm.hud.backGroundColor.getColor().getRGB()
                     );
                  }

                  GL11.glPushMatrix();
                  GL11.glScaled(1.75, 1.75, 0.0);
                  getFontRenderer()
                     .drawString(
                        "X",
                        (float)sr.getScaledWidth() / 1.5F / 1.75F
                           - (float)getFontRenderer().getStringWidth("X")
                           - (float)getFontRenderer().getStringWidth("enza") / 1.75F
                           - 0.25F,
                        1.0F,
                        mm.hud.color.getColor().getRGB(),
                        true,
                        0.5F
                     );
                  GL11.glScaled(1.0, 1.0, 0.0);
                  GL11.glPopMatrix();
                  getFontRenderer()
                     .drawString(
                        "enza",
                        (float)sr.getScaledWidth() / 1.5F
                           - 1.75F
                           - (float)getFontRenderer().getStringWidth("X") * 1.5F * 1.75F
                           - (float)getFontRenderer().getStringWidth("enza") / 1.5F
                           + 4.0F,
                        (float)(2 + getFontRenderer().FONT_HEIGHT) - 4.0F,
                        mm.hud.color.getColor().getRGB(),
                        true,
                        0.5F
                     );
            }

            GL11.glScaled(1.0, 1.0, 0.0);
            GL11.glPopMatrix();
            break;
         case "Basic":
             GregorianCalendar cal = (GregorianCalendar)GregorianCalendar.getInstance();
             Date time = new Date();
             cal.setTime(time);
             int h = mm.protector.isToggled() && mm.protector.protectTime.getBoolean() ? mm.protector.getRandomHour() : cal.get(10);
             String m = cal.get(12) <= 9 ? "0" + cal.get(12) : String.valueOf(cal.get(12));
             m = mm.protector.isToggled() && mm.protector.protectTime.getBoolean() ? String.valueOf(mm.protector.getRandomMinute()) : m;
             String printTime;
             if (cal.get(9) == 0) {
                printTime = h < 9 ? " (0" + h + ":" + m + " AM)" : " (" + h + ":" + m + " AM)";
             } else {
                printTime = h < 9 ? " (0" + h + ":" + m + " PM)" : " (" + h + ":" + m + " PM)";
             }

             String name = "Gugustus" + " " + Augustus.getInstance().getVersion();
             float width = (float)getFontRenderer().getStringWidth(name);
             yAdd = (float)(getFontRenderer().FONT_HEIGHT + 1);
             String var11 = mm.hud.side.getSelected();
             switch(var11) {
                case "Left":
                   if (mm.hud.backGround.getBoolean()) {
                      RenderUtil.drawFloatRect(
                         0.0F,
                         0.0F,
                         (float)(getFontRenderer().getStringWidth(printTime) + 3) + width,
                         (float)(getFontRenderer().FONT_HEIGHT + 1),
                         mm.hud.backGroundColor.getColor().getRGB()
                      );
                   }

                   getFontRenderer().drawString(name, 1.0F, 1.0F, mm.hud.color.getColor().getRGB(), true, 0.5F);
                   getFontRenderer().drawString(printTime, width, 1.0F, new Color(182, 186, 189).getRGB(), true, 0.5F);
                   break;
                case "Right":
                   if (mm.hud.backGround.getBoolean()) {
                      RenderUtil.drawFloatRect(
                         (float)(sr.getScaledWidth() - getFontRenderer().getStringWidth(printTime) - 3) - width,
                         0.0F,
                         (float)sr.getScaledWidth(),
                         (float)(getFontRenderer().FONT_HEIGHT + 1),
                         mm.hud.backGroundColor.getColor().getRGB()
                      );
                   }

                   getFontRenderer()
                      .drawString(
                         name,
                         (float)sr.getScaledWidth() - width - (float)getFontRenderer().getStringWidth(printTime),
                         1.0F,
                         mm.hud.color.getColor().getRGB(),
                         true,
                         0.5F
                      );
                   getFontRenderer()
                      .drawString(
                         printTime,
                         (float)(sr.getScaledWidth() - getFontRenderer().getStringWidth(printTime) - 1),
                         1.0F,
                         new Color(182, 186, 189).getRGB(),
                         true,
                         0.5F
                      );
                default:
                   break;
             }
             break;   // ← important, add this break if it's missing

         case "Icon": {
        	   int iconSize = 48;
        	   float margin = 4.0F;
        	   float iconX;
        	   float iconY = margin;

        	   ResourceLocation icon = loadIcon();
        	   if (icon == null) break;

        	   if (mm.hud.side.getSelected().equalsIgnoreCase("Left")) {
        	      iconX = margin;
        	   } else {
        	      iconX = sr.getScaledWidth() - iconSize - margin;
        	   }

        	   // Try this first (most common in your client)
        	   net.augustus.utils.skid.tomorrow.RenderUtil.drawCustomImageAlpha(
        	      iconX, iconY, iconSize, iconSize, icon, -1, 255
        	   );

        	   yAdd = iconSize + 6.0F;
        	   break;
        	}
          

          default:
             yAdd = 0.0F;
      }

      if (!mm.arrayList.sideOption.getSelected().equals(mm.hud.side.getSelected())) {
         yAdd = 0.0F;
      }
   }
   private static EntityLivingBase lastTarget = null;
   private static float animated;
   public static Color color = new Color(0, 0, 0, 100);
   public static void drawTargetHud() {
	   if (!(KillAura.target instanceof EntityPlayer)) return;

	   EntityPlayer target = (EntityPlayer) KillAura.target;
	   int x = (int) mm.hud.targethud_x.getValue();
	   int y = (int) mm.hud.targethud_y.getValue();

	   switch (mm.hud.targetMode.getSelected().toLowerCase()) {
	      case "other": {
	         GuiUtils.drawRect1(x, y, 200, 150, color.getRGB());
	         break;
	      }

	      case "basic": {
	         Color healthColor = new Color(getHealthColor(target));
	         String playerName = "Name: " + StringUtils.stripControlCodes(target.getName());
	         int distance = (int) mc.thePlayer.getDistanceToEntity(target);
	         float f1 = 133.0F / Minecraft.getDebugFPS() * 1.05F;
	         float f2 = 140.0F / target.getMaxHealth() * Math.min(target.getHealth(), target.getMaxHealth());

	         GuiUtils.drawRect1(x - 1, y - 1, 142, 44, new Color(0, 0, 0, 100).getRGB());
	         GuiUtils.drawRect1(x, y, 140, 40, new Color(0, 0, 0, 75).getRGB());
	         GuiUtils.drawRect1(x, y + 40, 140, 2, new Color(0, 0, 0).getRGB());

	         mc.fontRendererObj.drawString(playerName, (int)(x + 25), (int)(y + 4), -1);
	         mc.fontRendererObj.drawString("Distance: " + distance + "m", (int)(x + 25), (int)(y + 15), -1);
	         mc.fontRendererObj.drawString("Armor: " + Math.round(target.getTotalArmorValue()), (int)(x + 25), (int)(y + 25), -1);

	         if (mc.currentScreen == null)
	            GuiInventory.drawEntityOnScreen(x + 12, y + 31, 13, target.rotationYaw, -target.rotationPitch, target);

	         if (f2 < animated || f2 > animated) {
	            if (Math.abs(f2 - animated) <= f1) {
	               animated = f2;
	            } else {
	               animated += (animated < f2) ? (f1 * 3.0F) : -f1;
	            }
	         }
	         GuiUtils.drawRect1(x, y + 40, animated, 2, healthColor.getRGB());
	         break;
	      }

	      case "modern": {
	    	   // Rectangle style: [player head]  Name
	    	   //                                ===== health bar =====
	    	   // Head tints red when hit (no shake animation)
	    	   String name = StringUtils.stripControlCodes(target.getName());
	    	   float healthPercent = Math.min(Math.max(target.getHealth() / target.getMaxHealth(), 0f), 1f);

	    	   int barFill = new Color(230, 45, 45, 255).getRGB();
	    	   int barBg = new Color(40, 10, 10, 180).getRGB();
	    	   int bgColor = new Color(0, 0, 0, 120).getRGB();

	    	   float boxSize = 22f;
	    	   float pad = 5f;
	    	   float nameWidth = mc.fontRendererObj.getStringWidth(name);
	    	   float barWidth = Math.max(nameWidth + 4f, 90f);
	    	   float width = pad + boxSize + 6f + barWidth + pad;
	    	   float height = pad + boxSize + pad;

	    	   // rectangle background
	    	   Gui.drawRect(x, y, (int) (x + width), (int) (y + height), bgColor);

	    	   float boxX = x + pad;
	    	   float boxY = y + pad;

	    	   // dark rectangle frame behind head
	    	   Gui.drawRect((int) (boxX - 1), (int) (boxY - 1), (int) (boxX + boxSize + 1), (int) (boxY + boxSize + 1), new Color(0, 0, 0, 100).getRGB());

	    	   // player head — turns red when hit
	    	   if (target instanceof AbstractClientPlayer) {
	    	      AbstractClientPlayer abstractTarget = (AbstractClientPlayer) target;

	    	      GlStateManager.pushMatrix();
	    	      GlStateManager.enableTexture2D();
	    	      GlStateManager.enableBlend();
	    	      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
	    	      GlStateManager.disableDepth();
	    	      GlStateManager.disableLighting();
	    	      GlStateManager.disableAlpha();

	    	      // red tint when hurt
	    	      if (target.hurtTime > 0) {
	    	         float p = target.hurtTime / 10f;
	    	         // blend toward pure red as hurtTime is higher
	    	         GlStateManager.color(1f, 1f - p * 0.7f, 1f - p * 0.7f, 1f);
	    	      } else {
	    	         GlStateManager.color(1f, 1f, 1f, 1f);
	    	      }

	    	      mc.getTextureManager().bindTexture(abstractTarget.getLocationSkin());

	    	      // face
	    	      Gui.drawScaledCustomSizeModalRect(
	    	            boxX, boxY,
	    	            8f, 8f, 8f, 8f,
	    	            boxSize, boxSize,
	    	            64f, 64f
	    	      );
	    	      // hat / overlay
	    	      Gui.drawScaledCustomSizeModalRect(
	    	            boxX, boxY,
	    	            40f, 8f, 8f, 8f,
	    	            boxSize, boxSize,
	    	            64f, 64f
	    	      );

	    	      GlStateManager.enableAlpha();
	    	      GlStateManager.enableDepth();
	    	      GlStateManager.color(1f, 1f, 1f, 1f);
	    	      GlStateManager.popMatrix();
	    	   } else {
	    	      // fallback letter
	    	      String letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
	    	      int boxCol = target.hurtTime > 0
	    	            ? new Color(255, 40, 40, 255).getRGB()
	    	            : new Color(220, 40, 40, 255).getRGB();
	    	      Gui.drawRect((int) boxX, (int) boxY, (int) (boxX + boxSize), (int) (boxY + boxSize), boxCol);
	    	      int letterW = mc.fontRendererObj.getStringWidth(letter);
	    	      mc.fontRendererObj.drawStringWithShadow(
	    	            letter,
	    	            boxX + (boxSize - letterW) / 2f,
	    	            boxY + (boxSize - mc.fontRendererObj.FONT_HEIGHT) / 2f + 0.5f,
	    	            0xFFFFFFFF
	    	      );
	    	   }

	    	   // name
	    	   float infoX = boxX + boxSize + 6f;
	    	   mc.fontRendererObj.drawStringWithShadow(name, infoX, y + 5f, 0xFFFFFFFF);

	    	   // rectangle health bar
	    	   float barX = infoX;
	    	   float barY = y + height - pad - 5f;
	    	   float barHeight = 2.5f;

	    	   Gui.drawRect((int) barX, (int) barY, (int) (barX + barWidth), (int) (barY + barHeight), barBg);

	    	   float targetWidth = barWidth * healthPercent;
	    	   float speed = 260f / Math.max(Minecraft.getDebugFPS(), 30);
	    	   if (Math.abs(animated - targetWidth) <= speed) {
	    	      animated = targetWidth;
	    	   } else {
	    	      animated += (animated < targetWidth) ? speed : -speed;
	    	   }

	    	   float fillW = Math.min(Math.max(animated, 0f), barWidth);
	    	   if (fillW > 1f) {
	    	      Gui.drawRect((int) barX, (int) barY, (int) (barX + fillW), (int) (barY + barHeight), barFill);
	    	   }

	    	   break;
	    	}
	      case "targethub": {
	    	   String name = StringUtils.stripControlCodes(target.getName());
	    	   float healthPercent = Math.min(Math.max(target.getHealth() / target.getMaxHealth(), 0f), 1f);

	    	   float width = 135f;
	    	   float height = 36f;
	    	   float radius = 6f;

	    	   // More transparent background
	    	   RenderUtil.drawRoundedRect(x, y, width, height, radius, new Color(18, 18, 18, 100).getRGB());

	    	   // Head
	    	   float headSize = 24f;
	    	   float headX = x + 7;
	    	   float headY = y + 6;
	    	   float headRadius = 5f; // how round the head is

	    	   if (target instanceof AbstractClientPlayer) {
	    	      AbstractClientPlayer abstractTarget = (AbstractClientPlayer) target;

	    	      // ===== Make head rounded with stencil =====
	    	      GL11.glEnable(GL11.GL_STENCIL_TEST);
	    	      GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);

	    	      // Write rounded rect into stencil
	    	      GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
	    	      GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
	    	      GL11.glColorMask(false, false, false, false);

	    	      RenderUtil.drawRoundedRect(headX, headY, headSize, headSize, headRadius, -1);

	    	      // Only draw head where stencil is 1
	    	      GL11.glColorMask(true, true, true, true);
	    	      GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);
	    	      GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);

	    	      GlStateManager.pushMatrix();
	    	      GlStateManager.enableTexture2D();
	    	      GlStateManager.enableBlend();
	    	      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

	    	      if (target.hurtTime > 0) {
	    	         float p = target.hurtTime / 10f;
	    	         GlStateManager.color(1f, 1f - p * 0.7f, 1f - p * 0.7f, 1f);
	    	      } else {
	    	         GlStateManager.color(1f, 1f, 1f, 1f);
	    	      }

	    	      mc.getTextureManager().bindTexture(abstractTarget.getLocationSkin());
	    	      Gui.drawScaledCustomSizeModalRect(headX, headY, 8f, 8f, 8f, 8f, headSize, headSize, 64f, 64f);
	    	      Gui.drawScaledCustomSizeModalRect(headX, headY, 40f, 8f, 8f, 8f, headSize, headSize, 64f, 64f);

	    	      GlStateManager.color(1f, 1f, 1f, 1f);
	    	      GlStateManager.popMatrix();

	    	      GL11.glDisable(GL11.GL_STENCIL_TEST);
	    	   }

	    	   // Name
	    	   float textX = headX + headSize + 7;
	    	   mc.fontRendererObj.drawStringWithShadow(name, textX, y + 7, -1);

	    	   // Health bar
	    	   float barX = textX;
	    	   float barY = y + 22;
	    	   float barWidth = width - (textX - x) - 9;
	    	   float barHeight = 8f;

	    	   RenderUtil.drawRoundedRect(barX, barY, barWidth, barHeight, 2f, new Color(40, 15, 15, 160).getRGB());

	    	   float targetWidth = barWidth * healthPercent;

	    	   if (KillAura.target != lastTarget) {
	    	      animated = targetWidth;
	    	      lastTarget = KillAura.target;
	    	   }

	    	   float speed = 420f / Math.max(Minecraft.getDebugFPS(), 30);

	    	   if (Math.abs(animated - targetWidth) <= speed) {
	    	      animated = targetWidth;
	    	   } else {
	    	      animated += (animated < targetWidth) ? speed : -speed;
	    	   }

	    	   float fill = Math.min(Math.max(animated, 0f), barWidth);
	    	   if (fill > 0.5f) {
	    	      RenderUtil.drawRoundedRect(barX, barY, fill, barHeight, 2f, new Color(220, 40, 40).getRGB());
	    	   }

	    	   break;      
	    	}
	      }
	   }
   
   public static int getHealthColor(EntityLivingBase entityLivingBase) {
      float percentage = 100.0F * entityLivingBase.getHealth() / 2.0F / entityLivingBase.getMaxHealth() / 2.0F;
      return (percentage > 75.0F) ? 1703705 : ((percentage > 50.0F) ? 16776960 : ((percentage > 25.0F) ? 16733440 : 16713984));
   }

	

	private static void drawCircle(float x, float y, float radius, int start, int end) {
	    GL11.glBegin(GL11.GL_TRIANGLE_FAN);
	    GL11.glVertex2f(x, y);
	    for (int i = start; i <= end; i += 3) {
	        double angle = i * Math.PI / 180;
	        GL11.glVertex2d(x + Math.sin(angle) * radius, y + Math.cos(angle) * radius);
	    }
	    GL11.glEnd();
	}
   public static void drawCustomHotBar() {
      ScaledResolution sr = new ScaledResolution(mc);
      FontRenderer fr = mc.fontRendererObj;
      int i = mc.getNetHandler() != null && mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null
         ? mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).getResponseTime()
         : 0;
      int x = mm.protector.isToggled() ? (int)mc.thePlayer.posX + mm.protector.getRandomX() : (int)mc.thePlayer.posX;
      int y = (int)mc.thePlayer.posY;
      int z = mm.protector.isToggled() ? (int)mc.thePlayer.posZ + mm.protector.getRandomZ() : (int)mc.thePlayer.posZ;
      fr.drawString(
         "FPS: " + Minecraft.getDebugFPS() + "   Ping: " + i,
         (int)(4.0F + FontUtil.espHotbar.getStringWidth("A")),
         sr.getScaledHeight() - 20,
         Color.white.getRGB()
      );
      fr.drawString(
         "X: " + x + "  Y: " + y + "  Z: " + z,
         (int)(4.0F + FontUtil.espHotbar.getStringWidth("X")),
         sr.getScaledHeight() - 9,
         Color.white.getRGB()
      );
      FontUtil.espHotbar.drawStringWithShadow("G", 1.5, sr.getScaledHeight() - 20, Color.white.getRGB());
      if (!mm.protector.isToggled() || !mm.protector.protectTime.getBoolean()) {
         GregorianCalendar now = new GregorianCalendar();
         DateFormat df = DateFormat.getDateInstance(2);
         fr.drawString(
            df.format(now.getTime()),
            (float)(sr.getScaledWidth() - 10 - fr.getStringWidth(df.format(now.getTime()))),
            (float)(sr.getScaledHeight() - 1 - fr.FONT_HEIGHT),
            new Color(255, 255, 255, 221).getRGB(),
            true,
            0.5F
         );
         DateFormat df2 = DateFormat.getTimeInstance(3);
         fr.drawString(
            df2.format(now.getTime()),
            (float)(
               (double)(sr.getScaledWidth() - 10)
                  - (double)fr.getStringWidth(df2.format(now.getTime())) * 0.5
                  - (double)fr.getStringWidth(df.format(now.getTime())) * 0.5
            ),
            (float)(sr.getScaledHeight() - 11 - fr.FONT_HEIGHT),
            new Color(255, 255, 255, 221).getRGB(),
            true,
            0.5F
         );
      }
   }

   public static void drawCustomCrossHair() {
      ScaledResolution sr = new ScaledResolution(mc);
      double screenWidth = sr.getScaledWidth_double();
      double screenHeight = sr.getScaledHeight_double();
      Vec2d middle = new Vec2d(screenWidth / 2.0, screenHeight / 2.0);
      double crossHairWidth = mm.crossHair.width.getValue() / 2.0;
      double crossHairLength = mm.crossHair.length.getValue();
      double crossHairMargin = mm.crossHair.margin.getValue();
      int color = mm.crossHair.color.getColor().getRGB();
      if (mm.crossHair.rainbow.getBoolean()) {
         mm.crossHair
            .rainbowUtil
            .updateRainbow(
               mm.crossHair.rainbowSpeed.getValue() == 1000.0
                  ? (float)(mm.crossHair.rainbowSpeed.getValue() * 1.0E-5F)
                  : (float)(mm.crossHair.rainbowSpeed.getValue() * 1.0E-6F),
               255
            );
         color = mm.crossHair.rainbowUtil.getColor().getRGB();
      }

      RenderUtil.drawRect(middle.x - crossHairWidth, middle.y + crossHairMargin + crossHairLength, middle.x + crossHairWidth, middle.y + crossHairMargin, color);
      if (!mm.crossHair.tStyle.getBoolean()) {
         RenderUtil.drawRect(
            middle.x - crossHairWidth, middle.y - crossHairMargin - crossHairLength, middle.x + crossHairWidth, middle.y - crossHairMargin, color
         );
      }

      RenderUtil.drawRect(middle.x + crossHairMargin, middle.y + crossHairWidth, middle.x + crossHairMargin + crossHairLength, middle.y - crossHairWidth, color);
      RenderUtil.drawRect(middle.x - crossHairMargin - crossHairLength, middle.y + crossHairWidth, middle.x - crossHairMargin, middle.y - crossHairWidth, color);
      if (mm.crossHair.dot.getBoolean()) {
         RenderUtil.drawRect(middle.x - crossHairWidth, middle.y + crossHairWidth, middle.x + crossHairWidth, middle.y - crossHairWidth, color);
      }
   }

   private void drawArmorHud() {
      ScaledResolution sr = new ScaledResolution(mc);
      int height = sr.getScaledHeight() - 56;
      int width = sr.getScaledWidth() / 2 + 91;
      mc.getRenderItem().zLevel = -100.0F;
      if (mc.thePlayer.getCurrentArmor(3) != null) {
         mc.getRenderItem().renderItemIntoGUI(mc.thePlayer.getCurrentArmor(3), width - 81, height);
      }

      if (mc.thePlayer.getCurrentArmor(2) != null) {
         mc.getRenderItem().renderItemIntoGUI(mc.thePlayer.getCurrentArmor(2), width - 61, height);
      }

      if (mc.thePlayer.getCurrentArmor(1) != null) {
         mc.getRenderItem().renderItemIntoGUI(mc.thePlayer.getCurrentArmor(1), width - 41, height);
      }

      if (mc.thePlayer.getCurrentArmor(0) != null) {
         mc.getRenderItem().renderItemIntoGUI(mc.thePlayer.getCurrentArmor(0), width - 21, height);
      }
   }

   private ResourceLocation loadIcon() {
	      if (iconResourceLocation != null) {
	         return iconResourceLocation;
	      }

	      try {
	         InputStream is = GuiIngameHook.class.getClassLoader()
	                 .getResourceAsStream("ressources/icon/icon.png");

	         if (is == null) {
	            // fallback path
	            is = GuiIngameHook.class.getClassLoader()
	                    .getResourceAsStream("ressources/icon/icon3.png");
	         }

	         if (is == null) {
	            System.err.println("[HUD] Icon not found: ressources/icon/icon.png");
	            return null;
	         }

	         BufferedImage image = ImageIO.read(is);
	         is.close();

	         if (image == null) {
	            System.err.println("[HUD] Could not read icon image");
	            return null;
	         }

	         // Convert to ARGB to avoid palette / indexed color issues with DynamicTexture
	         if (image.getType() != BufferedImage.TYPE_INT_ARGB) {
	            BufferedImage converted = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
	            converted.getGraphics().drawImage(image, 0, 0, null);
	            image = converted;
	         }

	         // Downscale very large icons for performance and to avoid texture size problems
	         int maxSize = 256;
	         if (image.getWidth() > maxSize || image.getHeight() > maxSize) {
	            int newW = Math.min(image.getWidth(), maxSize);
	            int newH = Math.min(image.getHeight(), maxSize);
	            // keep aspect
	            float scale = Math.min((float)maxSize / image.getWidth(), (float)maxSize / image.getHeight());
	            newW = Math.max(1, (int)(image.getWidth() * scale));
	            newH = Math.max(1, (int)(image.getHeight() * scale));
	            BufferedImage scaled = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
	            java.awt.Graphics2D g = scaled.createGraphics();
	            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
	            g.drawImage(image, 0, 0, newW, newH, null);
	            g.dispose();
	            image = scaled;
	         }

	         // Prefer the same registration method used elsewhere in the client
	         iconResourceLocation = mc.getRenderManager().renderEngine.getDynamicTextureLocation("hudicon", new DynamicTexture(image));

	         return iconResourceLocation;
	      } catch (Exception e) {
	         e.printStackTrace();
	         System.err.println("[HUD] Error loading icon");
	         return null;
	      }
   }
   private void drawBlockDisplay() {
	   ScaledResolution sr = new ScaledResolution(mc);
	   String mode = mm.hud.displaymode.getSelected();
	   if(mc.thePlayer.inventory.getStackInSlot(mm.blockFly.getSlotID()) == null)
		   return;
	   switch(mode) {
		   case "Augustus": {
			   if(mm.hud.backGround2.getBoolean()) {
				   RectUtils.drawRoundedRect((sr.getScaledWidth() / 2) - 18, (sr.getScaledHeight() / 2) + 12, (sr.getScaledWidth() / 2) + 18, (sr.getScaledHeight() / 2) + 32, 3, mm.hud.backGroundColor2.getColor().getRGB());
			   }
			   Fonts.hudfont.drawString(mc.thePlayer.inventory.getStackInSlot(mm.blockFly.getSlotID()).stackSize + "", (sr.getScaledWidth() / 2) + 2, sr.getScaledHeight() / 2 + 19, -1);
		       GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		       GlStateManager.enableRescaleNormal();
		       GlStateManager.enableBlend();
		       GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
		       RenderHelper.enableGUIStandardItemLighting();
		       mc.getRenderItem().renderItemIntoGUI(mc.thePlayer.inventory.getStackInSlot(mm.blockFly.getSlotID()), (sr.getScaledWidth() / 2) - 16, (sr.getScaledHeight() / 2) + 14);
		       RenderHelper.disableStandardItemLighting();
		       GlStateManager.disableRescaleNormal();
		       GlStateManager.disableBlend();
			   break;
		   }
		   case "Rise": {
			   
			   break;
		   }
		   case "Smiple": {
			   
			   break;
		   }
	
	   }
   }

   // ===================== MYAU ARRAYLIST (rendered from GuiIngameHook) =====================
   private void renderMyauArrayList() {
      ScaledResolution sr = new ScaledResolution(mc);

      java.util.List<net.augustus.modules.Module> activeModules = mm.getActiveModules().stream()
            .sorted(java.util.Comparator.comparingInt(m -> -mc.fontRendererObj.getStringWidth(m.getDisplayName())))
            .collect(java.util.stream.Collectors.toList());

      float scale = 1.0F;
      float offsetX = 2.0F;
      float offsetY = 2.0F;
      boolean rightSide = mm.arrayList.sideOption.getSelected().equalsIgnoreCase("Right");
      boolean showBar = true;
      boolean shadow = true;
      float backgroundAlpha = 0.25F;

      // Optional: use offsets from ArrayList if available
      try {
         offsetX += (float) mm.arrayList.xOffset.getValue();
         offsetY += (float) mm.arrayList.yOffset.getValue();
      } catch (Exception ignored) {}

      float height = mc.fontRendererObj.FONT_HEIGHT - 1.0F;
      float x = offsetX + (showBar ? (shadow ? 2.0F : 1.0F) : 0.0F) * scale;
      float y = offsetY + 1.0F * scale;

      if (rightSide) {
         x = sr.getScaledWidth() - x;
      }

      // Adjust Y when HUD is on the same side
      if (mm.arrayList.sideOption.getSelected().equalsIgnoreCase(mm.hud.side.getSelected())) {
         switch (mm.hud.mode.getSelected()) {
            case "Ryu":
               y = mc.fontRendererObj.FONT_HEIGHT + 5F + offsetY;
               break;
            case "Old":
               y = 48F + offsetY;
               break;
            case "Other":
               y = (float) ((int) ((double) ((float) mc.fontRendererObj.FONT_HEIGHT * 1.75F + 4.0F + 1.0F) * 1.5)) + offsetY;
               break;
            case "Basic":
               y = (float) (mc.fontRendererObj.FONT_HEIGHT + 1) + offsetY;
               break;
         }
      }

      GlStateManager.pushMatrix();
      GlStateManager.scale(scale, scale, 0.0F);

      long time = System.currentTimeMillis();
      int offset = 0;

      for (net.augustus.modules.Module module : activeModules) {
         String name = module.getDisplayName();
         float totalWidth = (float) mc.fontRendererObj.getStringWidth(name);

         int color;
         if (mm.arrayList.rainbow.getBoolean()) {
            try {
               String rm = mm.arrayList.rainbowMode.getSelected().toLowerCase();
               if (rm.equals("astolfo")) {
                  color = net.augustus.utils.ColorUtils.blendRainbowColors(offset * (int) mm.arrayList.rainbowOffset.getValue());
               } else {
                  color = net.augustus.utils.skid.tomorrow.ColorUtils.rainbow((long) (offset * mm.arrayList.rainbowOffset.getValue()), 1.0f).getRGB();
               }
            } catch (Exception e) {
               float hue = ((time + offset * 150L) % 3000) / 3000.0F;
               color = Color.HSBtoRGB(hue, 0.7F, 1.0F);
            }
         } else if (mm.arrayList.randomColor.getBoolean()) {
            color = module.getColor().getRGB();
         } else {
            float hue = ((time + offset * 150L) % 3000) / 3000.0F;
            color = Color.HSBtoRGB(hue, 0.65F, 1.0F);
         }

         // Background
         if (backgroundAlpha > 0.01F) {
            Gui.drawRect(
                  (int) (x / scale - 1 - (rightSide ? totalWidth : 0)),
                  (int) (y / scale - (offset == 0 ? 1 : 0)),
                  (int) (x / scale + 1 + (rightSide ? 0 : totalWidth)),
                  (int) (y / scale + height + (offset == 0 ? 1 : 0)),
                  new Color(0, 0, 0, (int) (backgroundAlpha * 255)).getRGB()
            );
         }

         // Side bar
         if (showBar) {
            if (shadow) {
               Gui.drawRect(
                     (int) (x / scale + (rightSide ? 1 : -3)),
                     (int) (y / scale - (offset == 0 ? 1 : 0)),
                     (int) (x / scale + (rightSide ? 2 : -2)),
                     (int) (y / scale + height + 1),
                     color
               );
               Gui.drawRect(
                     (int) (x / scale + (rightSide ? 2 : -2)),
                     (int) (y / scale - (offset == 0 ? 1 : 0)),
                     (int) (x / scale + (rightSide ? 3 : -1)),
                     (int) (y / scale + height + 1),
                     (color & 0xFEFEFE) >> 1 | (color & 0xFF000000)
               );
            } else {
               Gui.drawRect(
                     (int) (x / scale + (rightSide ? 1 : -2)),
                     (int) (y / scale),
                     (int) (x / scale + (rightSide ? 2 : -1)),
                     (int) (y / scale + height),
                     color
               );
            }
         }

         // Module name
         float drawX = x / scale - (rightSide ? totalWidth : 0);
         if (shadow) {
            mc.fontRendererObj.drawStringWithShadow(name, drawX, y / scale, color);
         } else {
            mc.fontRendererObj.drawString(name, drawX, y / scale, color, false);
         }

         y += (height + (shadow ? 1.0F : 0.0F)) * scale;
         offset++;
      }

      GlStateManager.popMatrix();
   }

}

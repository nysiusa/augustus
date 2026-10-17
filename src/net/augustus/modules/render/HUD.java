package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.minecraft.util.MathHelper;

import static java.lang.Math.max;
import static java.lang.Math.min;

public class HUD extends Module {
   public StringValue side = new StringValue(1, "Side", this, "Left", new String[]{"Left", "Right"});
   public StringValue mode = new StringValue(4, "Mode", this, "Basic", new String[]{"None","Gugustus", "Basic", "Other", "Ryu", "Old", "CSGO","Icon"});
   public DoubleValue size = new DoubleValue(8, "Size", this, 0.6, 0.01, 2.0, 2);
   public BooleanValue gugustus_Time = new BooleanValue(10,"GugustusTime",this,false);
   public BooleanValue hotBar = new BooleanValue(5, "Hotbar", this, true);
   public BooleanValue armor = new BooleanValue(7, "Armor", this, true);
   public BooleanValue targethud = new BooleanValue(7, "TargetHud", this, true);
   public StringValue targetMode = new StringValue(69420, "TargetHud-Mode", this, "Basic", new String[]{"Basic", "Other","Modern","targethub"});
   public BooleanValue backGround = new BooleanValue(2, "BackGround", this, true);
   public ColorSetting backGroundColor = new ColorSetting(3, "BackGroundColor", this, new Color(0, 0, 0, 100));
   public ColorSetting color = new ColorSetting(6, "Color", this, Color.white);
   public DoubleValue targethud_x = new DoubleValue(12312124, "Targethud X", this, 0, 0, 2000, 0);
   public DoubleValue targethud_y = new DoubleValue(12312123, "Targethud Y", this, 0, 0, 2000, 0);
   public BooleanValue blockdisplay = new BooleanValue(7, "BlockDisplay", this, true);
   public StringValue displaymode = new StringValue(69420, "BlockDisplay-Mode", this, "Augustus", new String[]{"Augustus", "Rise", "Simple"});
   public BooleanValue backGround2 = new BooleanValue(2, "BlokDisplayBG", this, true);
   public ColorSetting backGroundColor2 = new ColorSetting(3, "BlokDisplayBGColor", this, new Color(0, 0, 0, 100));

   public HUD() {
      super("HUD", new Color(75, 166, 91), Categorys.RENDER);
   }

   public float[] getHSB(Integer value) {
      if (value == null) return new float[]{0.0F, 0.0F, 0.0F};
      float[] hsbValues = new float[3];

      float saturation, brightness;
      float hue;

      int cMax = max(value >>> 16 & 0xFF, value >>> 8 & 0xFF);
      if ((value & 0xFF) > cMax) cMax = value & 0xFF;

      int cMin = min(value >>> 16 & 0xFF, value >>> 8 & 0xFF);
      if ((value & 0xFF) < cMin) cMin = value & 0xFF;

      brightness = (float) cMax / 255.0F;
      saturation = cMax != 0 ? (float) (cMax - cMin) / (float) cMax : 0;

      if (saturation == 0) {
         hue = 0;
      } else {
         float redC = (float) (cMax - (value >>> 16 & 0xFF)) / (float) (cMax - cMin), // @off
                 greenC = (float) (cMax - (value >>> 8 & 0xFF)) / (float) (cMax - cMin),
                 blueC = (float) (cMax - (value & 0xFF)) / (float) (cMax - cMin); // @on

         hue = ((value >>> 16 & 0xFF) == cMax ?
                 blueC - greenC :
                 (value >>> 8 & 0xFF) == cMax ? 2.0F + redC - blueC : 4.0F + greenC - redC) / 6.0F;

         if (hue < 0) hue += 1.0F;
      }

      hsbValues[0] = hue;
      hsbValues[1] = saturation;
      hsbValues[2] = brightness;

      return hsbValues;
   }

   public int getArrayDynamic(float counter, int alpha) {
      float brightness = 1.0F - MathHelper.abs(MathHelper.sin((float) (counter % 6000F / 6000F * Math.PI * 2.0F)) * 0.6F);
      int rgbColor = color.getColor().getRGB();
      final float[] hudHSB = getHSB(rgbColor);
      Color color = Color.getHSBColor(hudHSB[0], hudHSB[1], brightness);
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha).getRGB();
   }
}

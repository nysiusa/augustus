package net.augustus.modules.render;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.augustus.events.EventEarlyTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class Cape extends Module {

   public StringValue mode = new StringValue(1, "Mode", this, "None", new String[]{
      "None",
      "Astolfo",
      "AstolfoBeta",
      "AstolfoBeta2",
      "Astolfotrap",
      "Augustus",
      "AugustusAmethyst",
      "AugustusCandy",
      "AugustusClassic",
      "AugustusLightBlue",
      "AugustusMagic",
      "AugustusMagma",
      "AugustusMango",
      "AugustusRose",
      "AugustusTitanium",
      "BlurSky",
      "BlurSky2",
      "Creeper",
      "Dog",
      "E",
      "Ejected",
      "Esound",
      "GigachadSound",
      "GommeHD",
      "Grim",
      "HorizonSunset",
      "Karhu",
      "Moon",
      "NightCity",
      "NoobiiHome",
      "Otter",
      "Pepe",
      "Pineapples",
      "Questionmark",
      "Rose",
      "Seal",
      "Sky"
   });

   public BooleanValue onlyOwn = new BooleanValue(2, "OnlyOwn", this, true);

   private final Map<String, ResourceLocation> capeCache = new HashMap<>();

   public Cape() {
      super("Cape", new Color(120, 180, 255), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.applyCape();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (mc.thePlayer != null) {
         mc.thePlayer.setLocationOfCape(null);
      }
   }

   @EventTarget
   public void onTick(EventEarlyTick event) {
      this.applyCape();
   }

   private void applyCape() {
      if (mc.thePlayer == null) return;
      mc.thePlayer.setLocationOfCape(this.getCape(mc.thePlayer));
   }

   public ResourceLocation getCape(AbstractClientPlayer player) {
      if (!this.isToggled()) {
         return null;
      }

      if (this.onlyOwn.getBoolean() && !(player instanceof EntityPlayerSP)) {
         return null;
      }

      String selected = this.mode.getSelected();
      if (selected.equalsIgnoreCase("None")) {
         return null;
      }

      return this.loadCape(selected);
   }

   private ResourceLocation loadCape(String name) {
      if (this.capeCache.containsKey(name)) {
         return this.capeCache.get(name);
      }

      String fileName;
      if (name.equalsIgnoreCase("HorizonSunset")) {
         fileName = "HorizonSunset by Xolitey.png";
      } else {
         fileName = name + ".png";
      }

      try {
         // IMPORTANT: path matches your folder → ressources/capes/
         InputStream is = Cape.class.getClassLoader().getResourceAsStream("ressources/capes/" + fileName);
         if (is == null) {
            System.err.println("[Cape] File not found: ressources/capes/" + fileName);
            return null;
         }

         BufferedImage image = ImageIO.read(is);
         is.close();

         if (image == null) {
            System.err.println("[Cape] Could not read image: " + fileName);
            return null;
         }

         DynamicTexture dynamicTexture = new DynamicTexture(image);
         ResourceLocation location = new ResourceLocation("customcape/" + name.toLowerCase());
         Minecraft.getMinecraft().getTextureManager().loadTexture(location, dynamicTexture);

         this.capeCache.put(name, location);
         return location;

      } catch (Exception e) {
         e.printStackTrace();
         System.err.println("[Cape] Error loading: " + fileName);
         return null;
      }
   }
}
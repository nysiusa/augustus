package net.augustus.font.testfontbase;

import java.awt.Font;
import java.io.InputStream;
import java.util.HashMap;
import net.augustus.font.CustomFontUtil;
import net.augustus.font.rapeMaster.RapeMasterFont;

public class FontUtil {
   public static volatile int completed;
   public static CustomFontUtil espHotbar;
   public static CustomFontUtil esp;
   public static CustomFontUtil espTitle;
   public static CustomFontUtil verdana;
   public static CustomFontUtil arial;
   public static CustomFontUtil roboto;
   public static CustomFontUtil comfortaa;
   public static RapeMasterFont rArial16;
   public static RapeMasterFont rArial18;
   public static RapeMasterFont rArial20;
   public static RapeMasterFont rArial22;
   public static RapeMasterFont rArial24;
   public static RapeMasterFont rArial26;
   public static RapeMasterFont rArial28;
   public static RapeMasterFont rArial32;
   public static CustomFontUtil borel;
   public static CustomFontUtil goldbill;
   public static CustomFontUtil jello;
   public static CustomFontUtil museosans;
   public static CustomFontUtil productsans;
   public static CustomFontUtil rubik;
   public static CustomFontUtil rubikBold;
   public static CustomFontUtil tahoma;
   public static CustomFontUtil tahomaBold;
   public static CustomFontUtil consolas;
   public static CustomFontUtil opensans;
   public static CustomFontUtil segoeui;
   public static CustomFontUtil light;
   public static CustomFontUtil arialBold;
   public static CustomFontUtil comfortaaBold;
   private static HashMap<String, InputStream> fontInputs = new HashMap<>();

   private static InputStream getInputSteam(String location) {
      InputStream is = null;
      if (!fontInputs.containsKey(location)) {
         is = FontUtil.class.getClassLoader().getResourceAsStream(location);
         fontInputs.put(location, is);
      } else {
         is = fontInputs.get(location);
      }

      return is;
   }

   private static Font getFont(String location, int size) {
      Font font = null;

      try {
         InputStream is = FontUtil.class.getClassLoader().getResourceAsStream(location);
         font = Font.createFont(0, is);
         font = font.deriveFont(0, (float)size);
      } catch (Exception var4) {
         var4.printStackTrace();
         System.err.println("Error loading font");
         font = new Font("default", 0, 10);
      }

      return font;
   }

   public static void bootstrap() {
	   // Original fonts
	   espHotbar   = new CustomFontUtil("Esp", getFont("esp.ttf", 44));
	   esp         = new CustomFontUtil("Esp", getFont("esp.ttf", 16));
	   verdana     = new CustomFontUtil("Verdana", getFont("verdana.ttf", 16));
	   arial       = new CustomFontUtil("Arial", getFont("arial.ttf", 16));
	   roboto      = new CustomFontUtil("Roboto", getFont("roboto.ttf", 16));
	   espTitle    = new CustomFontUtil("Esp", getFont("esp.ttf", 60));
	   comfortaa   = new CustomFontUtil("Comfortaa", getFont("comfortaa.ttf", 16));

	// New fonts from your ressources folder
	   borel         = new CustomFontUtil("Borel", getFont("ressources/borel.ttf", 16));
	   goldbill      = new CustomFontUtil("Goldbill", getFont("ressources/goldbill-xsextrabold.ttf", 16));
	   jello         = new CustomFontUtil("Jello", getFont("ressources/jello.ttf", 16));
	   museosans     = new CustomFontUtil("MuseoSans", getFont("ressources/museosans.ttf", 16));
	   productsans   = new CustomFontUtil("ProductSans", getFont("ressources/productsans.ttf", 16));
	   rubik         = new CustomFontUtil("Rubik", getFont("ressources/rubik.ttf", 16));
	   rubikBold     = new CustomFontUtil("RubikBold", getFont("ressources/rubik-bold.ttf", 16));
	   tahoma        = new CustomFontUtil("Tahoma", getFont("ressources/tahoma.ttf", 16));
	   tahomaBold    = new CustomFontUtil("TahomaBold", getFont("ressources/tahoma-bold.ttf", 16));
	   consolas      = new CustomFontUtil("Consolas", getFont("ressources/consolas.ttf", 16));
	   opensans      = new CustomFontUtil("OpenSans", getFont("ressources/opensans.ttf", 16));
	   segoeui       = new CustomFontUtil("SegoeUI", getFont("ressources/segoeui.ttf", 16));
	   light         = new CustomFontUtil("Light", getFont("ressources/Light.ttf", 16));
	   arialBold     = new CustomFontUtil("ArialBold", getFont("ressources/ArialB.ttf", 16));
	   comfortaaBold = new CustomFontUtil("ComfortaaBold", getFont("ressources/Comfortaa-Bold.ttf", 16));

	   // RapeMaster Arial sizes (original)
	   rArial16 = new RapeMasterFont(getFont("arial.ttf", 16), 16);
	   rArial18 = new RapeMasterFont(getFont("arial.ttf", 18), 18);
	   rArial20 = new RapeMasterFont(getFont("arial.ttf", 20), 20);
	   rArial22 = new RapeMasterFont(getFont("arial.ttf", 22), 22);
	   rArial24 = new RapeMasterFont(getFont("arial.ttf", 24), 24);
	   rArial26 = new RapeMasterFont(getFont("arial.ttf", 26), 26);
	   rArial28 = new RapeMasterFont(getFont("arial.ttf", 28), 28);
	   rArial32 = new RapeMasterFont(getFont("arial.ttf", 32), 32);
	}
}

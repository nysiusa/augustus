package net.augustus.ui.augustusmanager;

import java.awt.Color;
import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.ui.widgets.BGShaderButton;
import net.augustus.ui.widgets.CustomButton;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class AugustusBackgrounds extends GuiScreen {
   private GuiScreen parent;
   private float scrollOffset = 0; // Tracks the scroll position
   private static final float SCROLL_SPEED = 20.0F; // Pixels per scroll tick
   private static final int VISIBLE_HEIGHT = 200; // Visible area height for buttons
   private int backButtonY; // Store "Back" button's y-position
   private static final int BACK_BUTTON_HEIGHT = 20; // Height of "Back" button
   private static final float SHADER_BUTTON_HEIGHT = 11.0F; // Height of shader buttons

   public AugustusBackgrounds(GuiScreen parent) {
      this.parent = parent;
   }

   public GuiScreen start(GuiScreen parent) {
      this.parent = parent;
      return this;
   }

   @Override
   public void initGui() {
      super.initGui();
      ScaledResolution sr = new ScaledResolution(this.mc);
      this.buttonList.clear(); // Clear existing buttons
      // Add "Back" button
      backButtonY = sr.getScaledHeight() - sr.getScaledHeight() / 10;
      this.buttonList.add(
         new CustomButton(
            1, sr.getScaledWidth() / 2 - 100, backButtonY, 200, BACK_BUTTON_HEIGHT, "Back", Augustus.getInstance().getClientColor()
         )
      );
      int i = 0;
      int j = 2;

      // Add shader buttons with scroll offset
      for (String s : Augustus.getInstance().getBackgroundShaderUtil().getShaderNames()) {
         float x = (float)sr.getScaledWidth() / 2.0F - (float)this.fontRendererObj.getStringWidth(s) / 2.0F;
         float y = (float)(60 + i) - scrollOffset; // Apply scroll offset
         float widthh = (float)this.fontRendererObj.getStringWidth(s);
         float heightt = SHADER_BUTTON_HEIGHT;
         BGShaderButton button = new BGShaderButton(j, (int)x, (int)y, (int)widthh, (int)heightt, s, new Color(139, 141, 145, 255), new Color(67, 122, 163, 255));
         // Enable buttons only if they are in the visible area and not overlapping the "Back" button
         if (y >= 50 && y + heightt <= backButtonY) {
            button.enabled = true;
         } else {
            button.enabled = false;
         }
         this.buttonList.add(button);
         i += 13;
         ++j;
      }
   }

   @Override
   protected void actionPerformed(GuiButton button) throws IOException {
      if (button.id == 1) {
         this.mc.displayGuiScreen(this.parent);
      }

      for (String s : Augustus.getInstance().getBackgroundShaderUtil().getShaderNames()) {
         if (button.displayString.equals(s)) {
            Augustus.getInstance().getBackgroundShaderUtil().setCurrentShader(s);
         }
      }
   }

   @Override
   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      ScaledResolution sr = new ScaledResolution(this.mc);
      // Only process clicks for buttons within the visible area and not overlapping the "Back" button
      for (GuiButton button : this.buttonList) {
         if (button.enabled && button.mousePressed(this.mc, mouseX, mouseY)) {
            // Determine button height based on type
            float buttonHeight = button.id == 1 ? BACK_BUTTON_HEIGHT : SHADER_BUTTON_HEIGHT;
            // Ensure the button is not behind the "Back" button
            if (button.id == 1 || (button.y >= 50 && button.y + buttonHeight <= backButtonY)) {
               this.actionPerformed(button);
            }
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawBackground(0);
      super.drawScreen(mouseX, mouseY, partialTicks);
      ScaledResolution sr = new ScaledResolution(this.mc);
      GL11.glPushMatrix();
      GL11.glScaled(2.0, 2.0, 1.0);
      this.fontRendererObj
         .drawStringWithShadow(
            "Backgrounds",
            (float)sr.getScaledWidth() / 4.0F - (float)this.fontRendererObj.getStringWidth("Backgrounds") / 2.0F,
            10.0F,
            Color.lightGray.getRGB()
         );
      GL11.glScaled(1.0, 1.0, 1.0);
      GL11.glPopMatrix();

      // Draw scrollbar
      if (Augustus.getInstance().getBackgroundShaderUtil().getShaderNames().size() * 13 > VISIBLE_HEIGHT) {
         int scrollbarHeight = (int)((float)VISIBLE_HEIGHT / (Augustus.getInstance().getBackgroundShaderUtil().getShaderNames().size() * 13) * VISIBLE_HEIGHT);
         int scrollbarY = (int)(50 + (scrollOffset / (Augustus.getInstance().getBackgroundShaderUtil().getShaderNames().size() * 13 - VISIBLE_HEIGHT)) * (VISIBLE_HEIGHT - scrollbarHeight));
         this.drawRect(sr.getScaledWidth() - 10, scrollbarY, sr.getScaledWidth() - 5, scrollbarY + scrollbarHeight, new Color(255, 255, 255, 100).getRGB());
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         // Adjust scroll offset based on mouse wheel
         scrollOffset -= wheel > 0 ? SCROLL_SPEED : -SCROLL_SPEED;
         // Clamp scroll offset
         int maxScroll = Math.max(0, Augustus.getInstance().getBackgroundShaderUtil().getShaderNames().size() * 13 - VISIBLE_HEIGHT);
         scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
         // Reinitialize buttons to update their positions
         initGui();
      }
   }

   @Override
   protected void keyTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1 && this.mc.theWorld == null) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         super.keyTyped(typedChar, keyCode);
      }
   }
}
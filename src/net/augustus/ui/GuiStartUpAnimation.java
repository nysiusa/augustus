package net.augustus.ui;

import java.awt.Color;

import org.lwjgl.opengl.Display;

import net.augustus.Augustus;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.skid.lorious.ColorUtils;
import net.augustus.utils.skid.lorious.anims.Animation;
import net.augustus.utils.skid.lorious.anims.Easings;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

public class GuiStartUpAnimation extends GuiScreen{

	public Animation textXPos = new Animation();
	public Animation textYPos = new Animation();
	public Animation text2XPos = new Animation();
	public Animation text2YPos = new Animation();
	public Animation fade1 = new Animation();
	public Animation fade2 = new Animation();
	public TimeHelper timer = new TimeHelper();
	
	@Override
	public void initGui() {
		Display.setResizable(false);
		ScaledResolution sr = new ScaledResolution(mc);
		textXPos.setValue(sr.getScaledWidth());
		textYPos.setValue(sr.getScaledHeight() + sr.getScaledHeight() / 2);
		text2XPos.setValue(sr.getScaledWidth());
		text2YPos.setValue(sr.getScaledHeight() + sr.getScaledHeight() / 2 - 12);
		fade1.setValue(0.0f);
		fade2.setValue(0.0f);
		fade1.animate(1.0f, 500, Easings.SINE_BOTH);
		timer.reset();
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		ScaledResolution sr = new ScaledResolution(mc);
		float text1Target = (float) (sr.getScaledHeight() + sr.getScaledHeight() / 2.0 - 20.0 - (sr.getScaledHeight() / 8));
		float text2Target = sr.getScaledWidth() + 22;
		if(fade1.isDone() && textYPos.getTarget() != text1Target) {
			textYPos.animate(text1Target, 500, Easings.QUAD_BOTH);
		}
		if(textYPos.getValue() == text1Target && fade2.getTarget() != 1.0f) {
			fade2.animate(1.0f, 500, Easings.SINE_BOTH);
		}
		if(fade2.getValue() == 1.0f && text2XPos.getTarget() != text2Target) {
			text2XPos.animate(text2Target, 500, Easings.CIRC_BOTH);
		}
		if(text2XPos.getValue() == text2Target) {
			if(timer.reached(3000)) {
				mc.displayGuiScreen(new GuiMainMenu(true));
			}
		}
		Gui.drawRect(0, 0, width, height, 0xff000000);
        Augustus.getInstance().getLoriousFontService().getComfortaa38().drawCenteredString("Gugustus", (float)(this.textXPos.getValue() / 2.0), (float)(this.textYPos.getValue() / 2.0 - 20.0 - (sr.getScaledHeight() / 8)), -1, true, ColorUtils.getRainbow(4.0f, 0.5f, (float)fade1.getValue()), ColorUtils.getRainbow(4.0F, 0.5F, (float)fade1.getValue()));
        Augustus.getInstance().getLoriousFontService().getComfortaa38().drawCenteredString("Recode", (float)(this.text2XPos.getValue() / 2.0), (float)(this.text2YPos.getValue() / 2.0 - 20.0 - (sr.getScaledHeight() / 8)), -1, true, new Color(1.0f, 1.0f, 1.0f, (float)fade2.getValue()), new Color(1.0f, 1.0f, 1.0f, (float)fade2.getValue()));
	    fade1.updateAnimation();
		fade2.updateAnimation();
	    textYPos.updateAnimation();
	    text2XPos.updateAnimation();
	}

}

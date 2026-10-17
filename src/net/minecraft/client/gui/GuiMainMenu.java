package net.minecraft.client.gui;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.utils.interfaces.MM;
import net.augustus.utils.interfaces.SM;
import net.augustus.utils.skid.lorious.ColorUtils;
import net.augustus.utils.skid.lorious.LoriousButton;
import net.augustus.utils.skid.lorious.Timer;
import net.augustus.utils.skid.lorious.anims.Animation;
import net.augustus.utils.skid.lorious.anims.Easings;
import net.augustus.utils.sound.SoundUtil;
import org.lwjgl.opengl.Display;

public class GuiMainMenu extends GuiScreen {
	public Animation xPos = new Animation();
	public Animation yPos = new Animation();
	public Animation fade = new Animation();
	public Timer timer = new Timer();
	public boolean initialized;
	public List<LoriousButton> loriousButtons = new ArrayList();
	public boolean startup = false;
	public boolean played = false;

	public GuiMainMenu() {
	}

	public GuiMainMenu(boolean startup) {
		this.fade.setValue(255.0);
		this.fade.animate(0.0, 2000.0, Easings.SINE_BOTH);
		this.startup = startup;
	}

	public void initGui() {
		Display.setResizable(true);
		ScaledResolution sr = new ScaledResolution(this.mc);
		this.xPos.setValue((double)sr.getScaledWidth());
		this.yPos.setValue((double)(sr.getScaledHeight() + sr.getScaledHeight() / 2 - 50));
		this.fade.setValue(1.0);
		this.fade.animate(0.0, this.startup ? 1000.0 : 300.0, Easings.QUAD_BOTH);
		if (!this.initialized) {
			this.timer.startTimer();
			this.initialized = true;
		}

		this.loriousButtons.clear();
		this.loriousButtons.add(new LoriousButton(0, 0, 25, "Single Player"));
		this.loriousButtons.add(new LoriousButton(1, 0, 47, "Multi Player"));
		this.loriousButtons.add(new LoriousButton(2, 0, 69, "Options"));
		this.loriousButtons.add(new LoriousButton(666, 0, 91, "Client Manager"));
		this.loriousButtons.add(new LoriousButton(420, 0, 113, "Alt Manager"));
		this.loriousButtons.add(new LoriousButton(3, 0, 135, "Exit"));
	}

	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		ScaledResolution sr = new ScaledResolution(this.mc);
		Augustus.getInstance().getBackgroundShaderUtil().getCurrentShader().useBackGroundShader(Augustus.getInstance().getShaderSpeed());
		if (this.fade.getValue() == 0.0 && this.yPos.getTarget() != (double)sr.getScaledHeight()) {
			this.yPos.animate((double)sr.getScaledHeight(), this.startup ? 900.0 : 200.0, Easings.SINE_BOTH);
			if (this.startup && !this.played) {
				SoundUtil.play(SoundUtil.welcome);
				this.played = true;
				this.startup = false;
			}
		}

		if (sr.getScaledWidth() > 600 && sr.getScaledHeight() > 300) {
			this.mc.fontRendererObj.drawStringWithShadow("Developers: ModdinMC.rar, 晚饭.Zip", 3.0F, 3.0F, -1);
			this.mc.fontRendererObj.drawStringWithShadow("为什么要开挂！", 3.0F, 14.0F, -1);
			this.mc.fontRendererObj.drawStringWithShadow("菜就多練", 3.0F, 24.0F, -1);
			String s = MM.mm.getModules().size() + " modules and " + SM.sm.getStgs().size() + " settings loaded!";
			this.mc.fontRendererObj.drawStringWithShadow(s, (float)(sr.getScaledWidth() - 3 - this.mc.fontRendererObj.getStringWidth(s)), 3.0F, -1);
		}

		Gui.drawRect(0, 0, this.width, this.height, (new Color(0.0F, 0.0F, 0.0F, (float)this.fade.getValue())).getRGB());
		Augustus.getInstance().getLoriousFontService().getComfortaa38().drawCenteredString("Gugustus", (float)(this.xPos.getValue() / 2.0), (float)(this.yPos.getValue() / 2.0 - 20.0 - (double)(sr.getScaledHeight() / 8)), -1, true, ColorUtils.getRainbow(4.0F, 0.5F, 1.0F), ColorUtils.getRainbow(4.0F, 0.5F, 1.0F));
		Augustus.getInstance().getLoriousFontService().getComfortaa38().drawCenteredString("Recode", (float)(this.xPos.getValue() / 2.0 + 11.0), (float)(this.yPos.getValue() / 2.0 - 20.0 - (double)(sr.getScaledHeight() / 8) + 19.0), -1, false, new Color(1.0F, 1.0F, 1.0F), new Color(1.0F, 1.0F, 1.0F));
		Iterator var7 = this.loriousButtons.iterator();

		while(var7.hasNext()) {
			LoriousButton loriousButton = (LoriousButton)var7.next();
			if (this.yPos.getValue() == (double)sr.getScaledHeight()) {
				loriousButton.draw(mouseX, mouseY, (int)(this.xPos.getValue() / 2.0 - 100.0), (int)(this.yPos.getValue() / 2.0 - (double)(sr.getScaledHeight() / 8)));
			}
		}

		this.fade.updateAnimation();
		this.yPos.updateAnimation();
	}

	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		Iterator var4 = this.loriousButtons.iterator();

		while(var4.hasNext()) {
			LoriousButton loriousButton = (LoriousButton)var4.next();
			loriousButton.onClick(mouseX, mouseY, mouseButton);
		}

	}
}

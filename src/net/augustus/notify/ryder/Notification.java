package net.augustus.notify.ryder;

import net.augustus.font.UnicodeFontRenderer;
import net.augustus.notify.NotificationType;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.ResourceUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.skid.lorious.anims.Animation;
import net.augustus.utils.skid.lorious.anims.Easing;
import net.augustus.utils.skid.lorious.anims.Easings;
import net.augustus.utils.skid.tomorrow.AnimationUtils;
import net.augustus.utils.skid.tomorrow.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

import java.awt.*;

public class Notification {
    public float x;
    public float width, height;
    public String name;
    public float lastTime;
    public TimeHelper timer;
    public TimeHelper timer2 = new TimeHelper();;
    public NotificationType type;
    public boolean setBack;
    private float fy, cy = 0;
    private float durationBar = 0;
    private TimeHelper anitimer = new TimeHelper();
    private static UnicodeFontRenderer arial16;
    private AnimationUtils animationUtils = new AnimationUtils();
    private AnimationUtils animationUtils2 = new AnimationUtils();
    private ResourceLocation check = ResourceUtil.loadResourceLocation("pictures/check.png", "check");
    private ResourceLocation cross = ResourceUtil.loadResourceLocation("pictures/cross.png", "cross");;
    static {
        try {
            arial16 = new UnicodeFontRenderer(Font.createFont(0, GuiIngameHook.class.getResourceAsStream("/ressources/arial.ttf")).deriveFont(16F));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public Notification(String name, NotificationType type) {
        this.name = name;
        this.type = type;
        this.lastTime = 1.5f;
    }

    public Notification(String name, NotificationType type, float lastTime) {
        this.name = name;
        this.type = type;
        this.lastTime = lastTime;

    }

    public void render(float y) {
    	this.width = 170;
    	this.height = 28;
        fy = y;
        if (cy == 0) {
            cy = fy + 25;
        }
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        RenderUtil.drawRect((float) (sr.getScaledWidth_double() - x), cy, (float) ((sr.getScaledWidth_double() - x) + width), cy + height, 0x80000000);
        RenderUtil.drawRect((float) (sr.getScaledWidth_double() - x), cy + height - 1, (float) ((float) (sr.getScaledWidth_double() - x) + durationBar), cy + height, net.augustus.utils.skid.tomorrow.ColorUtils.rainbow(5000, 1.0f).getRGB());
        MC.mc.fontRendererObj.drawStringWithShadow(type.name(), (sr.getScaledWidth() - x) + 3, y + 3, -1);
        MC.mc.fontRendererObj.drawStringWithShadow(name, (sr.getScaledWidth() - x) + 3, y + 15, -1);
    }

    public void update() {
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        if (timer == null && Math.abs(x - width) < 0.1f) {
            timer = new TimeHelper();
            timer.reset();
        }
        if (anitimer.reached(10)) {
//            cy = animationUtils.animate(fy, cy, 0.1f);
        	if(timer2.reached(5)) {
	        	if(durationBar < 170) {
	        		durationBar++;
	        	}
	        	timer2.reset();
	        }
        	cy = fy;
            if (!setBack) {
                x = animationUtils2.animate(width, x, 0.1f);
            } else {
                x = animationUtils2.animate(0, x, 0.1f);
            }
            anitimer.reset();
        }
        
    }
}
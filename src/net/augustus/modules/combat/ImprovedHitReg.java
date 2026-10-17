package net.augustus.modules.combat;

import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.lenni0451.eventapi.reflection.EventTarget;

import java.awt.*;

public class ImprovedHitReg extends Module {


    public ImprovedHitReg() {
        super("ImprovedHitReg", Color.RED, Categorys.COMBAT);
    }

    @EventTarget
    public void onTick(EventTick e) {
        if (mm.improvedHitReg.isToggled()) {
            mc.leftClickCounter = 0;
        }
    }

}

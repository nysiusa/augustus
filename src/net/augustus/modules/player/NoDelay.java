package net.augustus.modules.player;

import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.lenni0451.eventapi.reflection.EventTarget;

import java.awt.*;

public class NoDelay extends Module {

    public final BooleanValue customJumpDelay = new BooleanValue(3,"CustomJumpDelay",this,false);
    public final DoubleValue jumpDelay = new DoubleValue(1,"JumpDelay",this,1,1,5,0);

    public NoDelay() {
        super("ImprovedJumpReg", Color.ORANGE, Categorys.MOVEMENT);
    }


    @EventTarget
    public void onTick(EventTick e) {
        if (mm.noDelay.isToggled()) {
            mc.thePlayer.setJumpTicks(0);
        } else {
            if (this.customJumpDelay.getBoolean()) {
                mc.thePlayer.setJumpTicks((int) jumpDelay.getValue());
            }
        }
    }

}

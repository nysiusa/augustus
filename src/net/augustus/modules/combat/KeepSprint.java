package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.lenni0451.eventapi.reflection.EventTarget;

public class KeepSprint extends Module {
    public BooleanValue ignoreKillAura = new BooleanValue(2781, "IgnoreKillAura", this, true);

    public KeepSprint() {
        super("KeepSprint", Color.BLUE, Categorys.COMBAT);
    }

    @EventTarget
    public void onAttackSlowDown(EventAttackSlowdown eventAttackSlowdown) {
        if (!this.ignoreKillAura.getBoolean() || !mm.killAura.isToggled() || KillAura.target == null) {
            eventAttackSlowdown.setCanceled(true);
        }
    }
}

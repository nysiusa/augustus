package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.EventSilentMove;
import net.augustus.events.EventTick;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.client.settings.KeyBinding;

public class NoVoid extends Module {
	

   public StringValue mode = new StringValue(30, "Mode", this, "Prevent", new String[]{"Prevent"});

   public NoVoid() {
      super("NoVoid", new Color(170, 181, 182, 255), Categorys.PLAYER);
   }

   @EventTarget
   public void onEventTick(EventTick eventTick) {
   }

   @EventTarget
   public void onEventUpdate(EventSilentMove eventSilentMove) {
   }
}

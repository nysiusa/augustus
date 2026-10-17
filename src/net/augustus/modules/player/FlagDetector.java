package net.augustus.modules.player;

import net.augustus.events.EventReadPacket;
import net.augustus.events.EventWorld;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.ChatUtil;
import net.lenni0451.eventapi.reflection.EventTarget;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class FlagDetector extends Module{
	
	public int MovementFlags = 0;
	
	public FlagDetector() {
		super("FlagDetector", Categorys.MISC);
	}
	
	@EventTarget
	public void onEventReadPacket(EventReadPacket e) {
		if(this.isToggled()) {
			if(e.getPacket() instanceof S08PacketPlayerPosLook) {
				++this.MovementFlags;
				ChatUtil.sendChat("Flag Detected: " + this.MovementFlags);
			}
		}
	}
	
	@EventTarget
	public void onWorld(EventWorld e) {
		this.MovementFlags = 0;
		ChatUtil.sendChat("Flags Reset");
	}

}

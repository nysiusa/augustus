package net.augustus.events;

import net.minecraft.network.Packet;

public class EventReceivePacket extends Event {
    private Packet packet;

    public Packet getPacket() {
        return this.packet;
    }

    public void setPacket(Packet packet) {
        this.packet = packet;
    }

    public EventReceivePacket(Packet packet) {
        this.packet = packet;
    }

    public void setCancelled() {
    }
}
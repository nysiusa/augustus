package net.augustus.utils;

import net.augustus.Augustus;
import net.minecraft.network.Packet;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;

import java.util.ArrayList;
import java.util.List;

import static net.augustus.utils.interfaces.MC.mc;

public class PacketUtils {
    public static List<Packet<?>> skipReceiveEvent = new ArrayList();

    public PacketUtils() {
    }

    public static void sendPacket(Packet<?> packet, boolean silent) {
        if (mc.thePlayer != null) {
            mc.getNetHandler().getNetworkManager().sendPacket(packet);
        }

    }

    public static void sendPacketNoEvent(Packet packet) {
        sendPacket(packet, true);
    }

    public static void sendPacket(Packet packet) {
        sendPacket(packet, false);
    }

    public static boolean isPacketValid(Packet packet) {
        return !(packet instanceof C00PacketLoginStart) && !(packet instanceof C00Handshake) && !(packet instanceof C00PacketServerQuery) && !(packet instanceof C01PacketPing);
    }

    public static void receivePacketNoEvent(Packet<INetHandlerPlayClient> packet) {
        try {
            skipReceiveEvent.add(packet);
            packet.processPacket(mc.getNetHandler());
        } catch (Exception var2) {
            Exception e = var2;
            e.printStackTrace();
        }

    }

    public static void receivePacket(Packet<INetHandlerPlayClient> packet) {
        try {
            packet.processPacket(mc.getNetHandler());
        } catch (Exception var2) {
            Exception e = var2;
            e.printStackTrace();
        }

    }
}


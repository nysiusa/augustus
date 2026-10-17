package net.augustus.modules.misc;

import java.awt.Color;

import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordRichPresence;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public class Discordrpc extends Module {

    private final String clientId = "944603218623733780";
    private boolean started;
    private Thread callbackThread;
    private long startTimestamp;

    public Discordrpc() {
        super("Discordrpc", new Color(88, 101, 242), Categorys.MISC);
    }

    @Override
    public void onEnable() {
        if (started)
            return;

        startTimestamp = System.currentTimeMillis();

        DiscordEventHandlers handlers = new DiscordEventHandlers.Builder()
                .setReadyEventHandler(user -> {
                    updatePresence();
                })
                .build();

        DiscordRPC.discordInitialize(clientId, handlers, true);

        callbackThread = new Thread(() -> {
            while (isToggled()) {
                DiscordRPC.discordRunCallbacks();
                updatePresence();

                try {
                    Thread.sleep(2000L);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Discord-RPC-Callback");

        callbackThread.setDaemon(true);
        callbackThread.start();

        started = true;
    }

    private void updatePresence() {
        Minecraft mc = Minecraft.getMinecraft();

        String details;

        if (mc.getCurrentServerData() != null) {
            details = "Playing on " + mc.getCurrentServerData().serverIP;
        } else if (mc.theWorld != null) {
            details = "Playing Lonely :(";
        } else {
            details = "Browsing the Main Menu";
        }

        DiscordRichPresence.Builder presence = new DiscordRichPresence.Builder("Cheating");
        presence.setDetails(details);
        presence.setBigImage("large", "");
        presence.setStartTimestamps(startTimestamp);

        DiscordRPC.discordUpdatePresence(presence.build());
    }

    @Override
    public void onDisable() {
        if (!started)
            return;

        if (callbackThread != null) {
            callbackThread.interrupt();
            callbackThread = null;
        }

        DiscordRPC.discordShutdown();
        started = false;
    }
}
package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.RenderUtil;
import net.augustus.utils.skid.lorious.anims.Animation;
import net.augustus.utils.skid.lorious.anims.Easings;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Dynamic Island for Augustus / Gugustus
 * Uses the client's own drawRoundedRect so corners actually show.
 */
public class DynamicIsland extends Module {

    public final StringValue align = new StringValue(1, "Align", this, "Center", new String[]{"Center", "Left"});
    public final BooleanValue showPing = new BooleanValue(2, "ShowPing", this, true);
    public final BooleanValue showServer = new BooleanValue(3, "ShowServer", this, true);
    public final ColorSetting backgroundColor = new ColorSetting(4, "Background", this, new Color(0, 0, 0, 140));
    public final ColorSetting accentColor = new ColorSetting(5, "Accent", this, new Color(80, 220, 120, 255));
    public final DoubleValue yOffset = new DoubleValue(6, "YOffset", this, 8.0, 0.0, 40.0, 1);
    public final DoubleValue radius = new DoubleValue(7, "Radius", this, 11.0, 4.0, 20.0, 1);

    private final Animation xAnim = new Animation();
    private final Animation yAnim = new Animation();
    private final Animation widthAnim = new Animation();
    private final Animation heightAnim = new Animation();

    private boolean positioned = false;
    private float targetWidth = 160f;
    private final float fixedHeight = 26f;

    public DynamicIsland() {
        super("DynamicIsland", new Color(100, 160, 255), Categorys.RENDER);
    }

    @Override
    public void onEnable() {
        positioned = false;
    }

    public void render() {
        if (!this.isToggled() || mc.thePlayer == null) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float height = fixedHeight;

        String clientName = "gugustus";
        String version = "r1.3";
        String server = "singleplayer";
        String pingStr = "0 ms";

        if (mc.getNetHandler() != null) {
            ServerData data = mc.getCurrentServerData();
            if (data != null) {
                server = data.serverIP;
                if (server.length() > 18) {
                    server = server.substring(0, 15) + "...";
                }
            }

            if (showPing.getBoolean()) {
                NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                long latency = 0;
                if (info != null) {
                    latency = info.getResponseTime();
                }
                if (latency < 2 && data != null) {
                    latency = data.pingToServer;
                }
                pingStr = latency + " ms";
            }
        }

        if (!showServer.getBoolean()) {
            server = "";
        }

        float nameW = mc.fontRendererObj.getStringWidth(clientName);
        float verW = mc.fontRendererObj.getStringWidth(version);
        float serverW = server.isEmpty() ? 0 : mc.fontRendererObj.getStringWidth(server);
        float pingW = showPing.getBoolean() ? mc.fontRendererObj.getStringWidth(pingStr) : 0;

        targetWidth = 16 + nameW + 8 + verW + (serverW > 0 ? 12 + serverW : 0) + (pingW > 0 ? 10 + pingW : 0) + 12;
        targetWidth = Math.max(110f, targetWidth);

        float targetX;
        float targetY = (float) yOffset.getValue();

        if (align.getSelected().equalsIgnoreCase("Left")) {
            targetX = 6f;
            targetY = (float) yOffset.getValue() + 2f;
        } else {
            targetX = (sr.getScaledWidth() - targetWidth) / 2f;
        }

        if (!positioned) {
            xAnim.setValue(targetX);
            yAnim.setValue(targetY);
            widthAnim.setValue(targetWidth);
            heightAnim.setValue(height);
            positioned = true;
        } else {
            if (Math.abs(xAnim.getTarget() - targetX) > 0.5) {
                xAnim.animate(targetX, 250, Easings.CUBIC_OUT);
            }
            if (Math.abs(yAnim.getTarget() - targetY) > 0.5) {
                yAnim.animate(targetY, 250, Easings.CUBIC_OUT);
            }
            if (Math.abs(widthAnim.getTarget() - targetWidth) > 0.5) {
                widthAnim.animate(targetWidth, 250, Easings.CUBIC_OUT);
            }
            if (Math.abs(heightAnim.getTarget() - height) > 0.5) {
                heightAnim.animate(height, 250, Easings.CUBIC_OUT);
            }
        }

        xAnim.updateAnimation();
        yAnim.updateAnimation();
        widthAnim.updateAnimation();
        heightAnim.updateAnimation();

        float x = (float) xAnim.getValue();
        float y = (float) yAnim.getValue();
        float w = (float) widthAnim.getValue();
        float h = (float) heightAnim.getValue();
        float rad = (float) radius.getValue();
        if (rad > h / 2f) rad = h / 2f;

        // === BACKGROUND – client built-in rounded rect (transparent) ===
        int bg = backgroundColor.getColor().getRGB();
        // keep it transparent
        if (((bg >> 24) & 0xFF) > 170) {
            bg = (bg & 0x00FFFFFF) | (140 << 24);
        }

        RenderUtil.drawRoundedRect(x, y, w, h, rad, bg);

        // soft top line
        RenderUtil.drawFloatRect(x + rad * 0.6f, y + 1.0f, x + w - rad * 0.6f, y + 1.8f, new Color(255, 255, 255, 22).getRGB());

        // === TEXT ===
        int accent = accentColor.getColor().getRGB();
        int white = 0xFFFFFFFF;
        int muted = new Color(160, 160, 160, 230).getRGB();

        float textY = y + (h - mc.fontRendererObj.FONT_HEIGHT) / 2f + 0.5f;

        mc.fontRendererObj.drawStringWithShadow(clientName, x + 10, textY, accent);

        float cursor = x + 10 + nameW + 7;

        mc.fontRendererObj.drawString(version, cursor, textY, muted);
        cursor += verW + 7;

        if (!server.isEmpty()) {
            RenderUtil.drawRect(cursor, y + 6.5f, cursor + 1f, y + h - 6.5f, new Color(100, 100, 100, 140).getRGB());
            cursor += 6;
            mc.fontRendererObj.drawString(server, cursor, textY, white);
            cursor += serverW + 7;
        }

        if (showPing.getBoolean() && !pingStr.equals("0 ms")) {
            RenderUtil.drawRect(cursor, y + 6.5f, cursor + 1f, y + h - 6.5f, new Color(100, 100, 100, 140).getRGB());
            cursor += 6;
            mc.fontRendererObj.drawString(pingStr, cursor, textY, muted);
        }
    }
}

package net.augustus.events;

import net.minecraft.client.gui.ScaledResolution;

public class EventRender2D extends Event {
    private int scaledX;
    private int scaledY;
    public float partialTicks;
    public ScaledResolution resolution;

    public EventRender2D(int scaledX, int scaledY) {
        this.scaledX = scaledX;
        this.scaledY = scaledY;
    }

    public int getScaledX() {
        return this.scaledX;
    }

    public void setScaledX(int scaledX) {
        this.scaledX = scaledX;
    }

    public int getScaledY() {
        return this.scaledY;
    }


    public float getPartialTicks() {
        return this.partialTicks;
    }

    public ScaledResolution getResolution() {
        return this.resolution;
    }

    public void setScaledY(int scaledY) {
        this.scaledY = scaledY;
    }
}



package net.augustus.events;

public class EventShaderRender extends Event {
    private boolean bloom;

    public EventShaderRender(boolean bloom) {
        this.bloom = bloom;
    }

    public boolean isBloom() {
        return this.bloom;
    }

    public void setBloom(boolean bloom) {
        this.bloom = bloom;
    }
}


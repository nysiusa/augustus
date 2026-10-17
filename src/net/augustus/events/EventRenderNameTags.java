package net.augustus.events;

import net.minecraft.entity.Entity;

public class EventRenderNameTags extends Event {
    private static Entity target;

    public EventRenderNameTags(Entity entity) {
        target = entity;
    }

    public Entity getTarget() {
        return target;
    }
}

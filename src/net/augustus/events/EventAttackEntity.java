package net.augustus.events;

import net.minecraft.entity.Entity;

public class EventAttackEntity extends Event {

    private final boolean pre;
    private Entity target;
    boolean forced;


    public EventAttackEntity(final Entity entity, final boolean pre) {
        this.target = entity;
        this.pre = pre;
    }

    public boolean isPre() {
        return this.pre;
    }

    public boolean isPost() {
        return !this.pre;
    }


    public void setForced(boolean forced) {
        this.forced = forced;
    }

    public boolean isForced() {
        return this.forced;
    }


}


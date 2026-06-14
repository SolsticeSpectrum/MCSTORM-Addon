package org.darkreaper.darkhack.events;

public class EntityControlEvent {

    private static final EntityControlEvent INSTANCE = new EntityControlEvent();

    public Boolean canBeControlled;

    public static EntityControlEvent get(Boolean shouldBeControlled) {
        INSTANCE.canBeControlled = shouldBeControlled;
        return INSTANCE;
    }

    public void setControllable(Boolean shouldBeControlled) {
        this.canBeControlled = shouldBeControlled;
    }
}

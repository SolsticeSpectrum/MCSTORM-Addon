package org.mcstorm.events;

import meteordevelopment.meteorclient.events.Cancellable;

public class SendMovementPacketsCancellableEvent extends Cancellable {
    private static final SendMovementPacketsCancellableEvent INSTANCE = new SendMovementPacketsCancellableEvent();

    public static SendMovementPacketsCancellableEvent get() {
        return INSTANCE;
    }
}

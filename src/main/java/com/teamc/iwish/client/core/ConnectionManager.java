/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 *
 * @author youssefmohamed
 */
public class ConnectionManager {

    public enum Source {
        HTTP,
        WEBSOCKET
    }

    private final Map<Source, Boolean> connectionStates =
            new EnumMap<>(Source.class);

    private final CopyOnWriteArrayList<Consumer<Boolean>> listeners =
            new CopyOnWriteArrayList<>();

    private volatile boolean disconnected = false;

    public ConnectionManager() {
    }

    public void setAvailable(Source source, boolean available) {

        boolean newDisconnectedState;
        synchronized (this) {
            connectionStates.put(source, available);
            newDisconnectedState = connectionStates.values()
                    .stream()
                    .anyMatch(state -> !state);
            if (newDisconnectedState == disconnected) {
                return;
            }

            disconnected = newDisconnectedState;
        }

        for (Consumer<Boolean> listener : listeners) {
            listener.accept(newDisconnectedState);
        }
    }

    public void addListener(Consumer<Boolean> listener) {
        listeners.add(listener);
        listener.accept(disconnected);
    }

    public void removeListener(Consumer<Boolean> listener) {
        listeners.remove(listener);
    }

    public boolean isDisconnected() {
        return disconnected;
    }
}
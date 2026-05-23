package com.finalaby.client.pattern.observer;

public interface PlayerSubject {
    void attach(PlayerObserver observer);
    void detach(PlayerObserver observer);
    void notifyObservers();
}

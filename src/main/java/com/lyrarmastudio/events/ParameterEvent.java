package com.lyrarmastudio.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ParameterEvent<T> {
    private List<Consumer<T>> listeners = new ArrayList<>();

    public void addListener(Consumer<T> listener) {
        listeners.add(listener);
    }

    public void removeListener(Consumer<T> listener) {
        listeners.remove(listener);
    }

    public void invoke(T data) {
        for (Consumer<T> listener : new ArrayList<>(listeners)) {
            listener.accept(data);
        }
    }

    public void clear() {
        listeners.clear();
    }
}


package com.lyrarmastudio.client.data.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CustomDataBuffer {
    private List<Consumer<Object>> listeners = new ArrayList<>();

    public void updateData(Object data) {
        listeners.forEach(objectConsumer -> objectConsumer.accept(data));
    }

    public void addListener(Consumer<Object> listener){
        if (listener != null){
            listeners.add(listener);
        }
    }

    public void removeListener(Consumer<Object> listener){
        if (listener != null){
            listeners.remove(listener);
        }
    }
}

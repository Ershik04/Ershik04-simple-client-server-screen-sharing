package com.lyrarmastudio;

import com.lyrarmastudio.client.ClientMain;

public abstract class UpdateableObject implements Runnable {

    private Thread updateThread;

    public UpdateableObject(){
        startUpdate();
    }

    @Override
    public void run() {
        long interval = 1_000_000_000 / ClientMain.screensPerSecond;
        long lastTime = System.nanoTime();
        long timer = System.currentTimeMillis();
        int frames = 0;

        while (!Thread.currentThread().isInterrupted()) {
            long now = System.nanoTime();
            long updateLength = now - lastTime;

            if (updateLength >= interval) {
                lastTime = now;

                update();

                frames++;

                if (System.currentTimeMillis() - timer >= 1000) {
                    timer += 1000;
                    //System.out.println(Thread.currentThread().getName() + " FPS: " + frames);
                    frames = 0;
                }
            } else {
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void startUpdate() {
        if (updateThread == null || !updateThread.isAlive()) {
            updateThread = new Thread(this, getClass().getSimpleName() + hashCode());
            updateThread.start();
        }
    }

    // Performed every frame
    public abstract void update();
}

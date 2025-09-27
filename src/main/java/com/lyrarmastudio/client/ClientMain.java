package com.lyrarmastudio.client;

import com.lyrarmastudio.client.data.loading.ServerDataLoader;
import com.lyrarmastudio.client.data.storage.CustomDataBuffer;
import com.lyrarmastudio.client.render.RenderController;
import com.lyrarmastudio.client.render.RenderWindow;
import com.lyrarmastudio.client.screenshoter.RobotScreenScreenshoter;
import com.lyrarmastudio.client.screenshoter.ScreenshoterController;
import com.lyrarmastudio.client.screenshotsaver.ScreenshotSaver;
import com.lyrarmastudio.client.screenshotsaver.ServerScreenshotSaver;


public class ClientMain {

    // Server data start
    public static final String SERVER_HOST = "localhost";
    public static final int SERVER_PORT = 12345;
    // Server data end

    public static int screensPerSecond = 30;

    public static void main(String[] args) {

        if (args.length < 2) return;
        String mode = args[1];

        // Create data buffer and render window first so listeners are registered before data arrives
        CustomDataBuffer screenshotDataBuffer = new CustomDataBuffer();
        new RenderController(new RenderWindow(), screenshotDataBuffer);

        // Start server data loader (it will request images periodically)
        new ServerDataLoader(screenshotDataBuffer, args[0], mode); // local/server

        if (!mode.equals("out")) return;
        // Start taking screenshots and sending them to server
        RobotScreenScreenshoter screenshoter = new RobotScreenScreenshoter();
        ScreenshotSaver screenshotSaver =  new ServerScreenshotSaver(); // local/server
        ScreenshoterController screenshoterController = new ScreenshoterController(screenshoter, screenshotSaver);
        screenshoterController.changeScreenshoterControllerState(true);
    }
}
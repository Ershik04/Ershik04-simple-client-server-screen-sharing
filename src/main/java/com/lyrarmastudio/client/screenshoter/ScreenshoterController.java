package com.lyrarmastudio.client.screenshoter;

import com.lyrarmastudio.UpdateableObject;
import com.lyrarmastudio.client.screenshotsaver.ScreenshotSaver;

public class ScreenshoterController extends UpdateableObject {

    private Screenshoter screenshoter;
    private ScreenshotSaver screenshotSaver;
    private boolean isRunning;

    public ScreenshoterController(Screenshoter screenshoter, ScreenshotSaver screenshotSaver){
        this.screenshoter = screenshoter;
        this.screenshotSaver = screenshotSaver;
    }

    // Controls the operation of the screenshotTakingController method
    public void changeScreenshoterControllerState(boolean isRunning){
        this.isRunning = isRunning;
    }

    // screenshotTakingController takes a screenshot of the user's screen using the specified FPS
    public void screenshotTakingController(){
        if (isRunning)
            takeScreenshot();
    }

    // Takes and saves screenshot of the user's screen
    private void takeScreenshot(){
        if (screenshoter != null && screenshotSaver != null){
            var screenshotSize = screenshoter.getScreenshotSize();
            var screenshot = screenshoter.takeScreenshot(screenshotSize);

            screenshotSaver.saveScreenshot(screenshot);
        }
    }

    @Override
    public void update() {
        screenshotTakingController();
    }
}

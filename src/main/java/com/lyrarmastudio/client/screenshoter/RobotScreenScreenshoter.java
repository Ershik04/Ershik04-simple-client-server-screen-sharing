package com.lyrarmastudio.client.screenshoter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RobotScreenScreenshoter implements Screenshoter{
    @Override
    public Rectangle getScreenshotSize() {
        return new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
    }

    @Override
    public BufferedImage takeScreenshot(Rectangle screenRect) {
        try {
            Robot robot = new Robot();
            BufferedImage screenImage = robot.createScreenCapture(screenRect);
            return screenImage;
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }
    }
}

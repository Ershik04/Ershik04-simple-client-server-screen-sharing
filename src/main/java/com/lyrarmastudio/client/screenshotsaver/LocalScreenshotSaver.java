package com.lyrarmastudio.client.screenshotsaver;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;


public class LocalScreenshotSaver implements ScreenshotSaver {

    @Override
    public void saveScreenshot(BufferedImage image) {
        try {
            ImageIO.write(image, "png", new File("screenshot.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}

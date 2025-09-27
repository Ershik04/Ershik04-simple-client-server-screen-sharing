package com.lyrarmastudio.client.screenshoter;

import java.awt.*;
import java.awt.image.BufferedImage;

public interface Screenshoter {
    public Rectangle getScreenshotSize();
    public BufferedImage takeScreenshot(Rectangle screenRect);
}

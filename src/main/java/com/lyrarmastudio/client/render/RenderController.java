package com.lyrarmastudio.client.render;

import com.lyrarmastudio.client.data.storage.CustomDataBuffer;
import java.awt.image.BufferedImage;

public class RenderController {

    private RenderWindow renderWindow;
    private CustomDataBuffer dataBuffer;

    public RenderController(RenderWindow renderWindow, CustomDataBuffer dataBuffer){
        this.renderWindow = renderWindow;
        this.dataBuffer = dataBuffer;
        if (this.dataBuffer != null){
            dataBuffer.addListener(image -> renderScreenshotToWindow((BufferedImage) image));
        }
    }

    public void renderScreenshotToWindow(BufferedImage screenshot){
        if (renderWindow != null && screenshot != null){
            renderWindow.updateFrame(screenshot);
        }
    }
}

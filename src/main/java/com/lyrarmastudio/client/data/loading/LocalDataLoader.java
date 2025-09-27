package com.lyrarmastudio.client.data.loading;

import com.lyrarmastudio.UpdateableObject;
import com.lyrarmastudio.client.data.storage.CustomDataBuffer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class LocalDataLoader extends UpdateableObject implements DataLoader {

    private CustomDataBuffer dataBuffer;

    public LocalDataLoader(CustomDataBuffer dataBuffer){
        this.dataBuffer = dataBuffer;
    }

    @Override
    public Object loadData() {
        try {
            File imageFile = new File("screenshot.png");
            BufferedImage image = ImageIO.read(imageFile);

            if (image == null) {
                throw new IOException("The image format is not supported");
            }

            return image;
        } catch (IOException e) {
            System.err.println("Image loading error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void update() {
        dataBuffer.updateData(loadData());
    }
}

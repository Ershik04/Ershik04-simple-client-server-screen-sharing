package com.lyrarmastudio.client.screenshotsaver;

import com.lyrarmastudio.client.ClientMain;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.*;
import java.net.Socket;

public class ServerScreenshotSaver implements ScreenshotSaver {

    @Override
    public void saveScreenshot(BufferedImage image) {
        try {
            ImageIO.write(image, "png", new File("screenshot_temp.png"));
            sendScreenshotToServer("screenshot_temp.png");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Send screenshot to the server specified in MainClient
    private void sendScreenshotToServer(String fileName){
        File imageFile = new File(fileName);

        if (!imageFile.exists()) {
            System.err.println("File not found: " + fileName);
            return;
        }

        try (Socket socket = new Socket(ClientMain.SERVER_HOST, ClientMain.SERVER_PORT);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             FileInputStream fileInputStream = new FileInputStream(imageFile)) {

            System.out.println("Connection to server...");

            byte[] imageData = fileInputStream.readAllBytes();
            int fileSize = imageData.length;

            System.out.println("Image size: " + fileSize + " bytes");

            // Send command then size as 4-byte int and then data
            dos.writeUTF("UPLOAD");

            dos.writeInt(fileSize);
            dos.write(imageData);
            dos.flush();

            System.out.println("The image has been sent successfully");

            // Optionally read acknowledgement
            try (DataInputStream dis = new DataInputStream(socket.getInputStream())) {
                String ack = dis.readUTF();
                System.out.println("Server ack: " + ack);
            } catch (IOException ignored) {
            }

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}

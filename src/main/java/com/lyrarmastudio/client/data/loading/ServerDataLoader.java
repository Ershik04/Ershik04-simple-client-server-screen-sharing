package com.lyrarmastudio.client.data.loading;

import com.lyrarmastudio.UpdateableObject;
import com.lyrarmastudio.client.ClientMain;
import com.lyrarmastudio.client.data.storage.CustomDataBuffer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.InetAddress;
import java.net.Socket;

public class ServerDataLoader extends UpdateableObject implements DataLoader {
    private CustomDataBuffer dataBuffer;
    private String dataProviderAddress;

    public ServerDataLoader(CustomDataBuffer dataBuffer, String dataProviderAddress, String mode){
        this.dataBuffer = dataBuffer;
        if (!mode.equals("out")) {
            this.dataProviderAddress = dataProviderAddress;
        } else {
            this.dataProviderAddress = dataProviderAddress;
        }
        System.out.println(this.dataProviderAddress + " " + !mode.equals("out"));
    }

    @Override
    public Object loadData() {
        try {
            String imageName = dataProviderAddress + "_screenshot.png";
            BufferedImage image = receiveImageFromServer(imageName);

            if (image != null) {
                System.out.println("The image has been get");
                System.out.println("File size: " + image.getWidth() + "x" + image.getHeight());

                ImageIO.write(image, "png", new File("downloaded_" + imageName));
                System.out.println("Saved as: downloaded" + imageName);
                return image;
            } else {
                System.out.println("Get image error");
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static BufferedImage receiveImageFromServer(String imageName) throws IOException {
        try (Socket clientSocket = new Socket(ClientMain.SERVER_HOST, ClientMain.SERVER_PORT);
             DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());
             DataInputStream dis = new DataInputStream(clientSocket.getInputStream())) {

            System.out.println(imageName);

            // Send GET command followed by the requested image name
            dos.writeUTF("GET");
            dos.writeUTF(imageName);
            dos.flush();

            String status = dis.readUTF();

            if ("ERROR".equals(status)) {
                String errorMessage = dis.readUTF();
                System.err.println("Server error: " + errorMessage);
                return null;
            }

            if ("OK".equals(status)) {
                int imageSize = dis.readInt();
                System.out.println("Get file with size: " + imageSize + " bytes");

                byte[] imageData = new byte[imageSize];
                dis.readFully(imageData);

                return bytesToBufferedImage(imageData);
            }

            return null;
        }
    }

    private static BufferedImage bytesToBufferedImage(byte[] imageData) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(imageData)) {
            return ImageIO.read(bais);
        }
    }

    @Override
    public void update() {
        if (dataBuffer != null){
            dataBuffer.updateData(loadData());
        }
    }
}

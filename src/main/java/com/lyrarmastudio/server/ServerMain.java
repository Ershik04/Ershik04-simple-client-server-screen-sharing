package com.lyrarmastudio.server;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetSocketAddress;

public class ServerMain {

    private static final int PORT = 12345;

    private static final String SAVE_DIR = "received_images";


    public static void main(String[] args) {
        try {
            File saveDir = new File(SAVE_DIR);
            boolean created = saveDir.exists() || saveDir.mkdirs();
            String startupMsg = "Save dir: " + saveDir.getAbsolutePath() + " exists=" + saveDir.exists() + " createdOrExists=" + created;
            System.out.println(startupMsg);

            ServerSocket serverSocket = null;
            try {
            // Create unbound ServerSocket to allow setReuseAddress
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(PORT));
            String started = "Server started at port: " + PORT;
            System.out.println(started);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientMsg = "Client connected: " + getClientAddress(clientSocket);
                System.out.println(clientMsg);

                new Thread(() -> {
                    try (DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
                         DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream())) {

                        String command = dis.readUTF();
                        System.out.println("Command: " + command + " from " + clientSocket.getInetAddress());

                        if ("UPLOAD".equals(command)) {
                            serverUPLOAD(dis, dos, clientSocket);
                        } else if ("GET".equals(command)) {
                            serverGET(dis, dos, clientSocket);
                        } else {
                            String unk = "Unknown command: " + command;
                            System.err.println(unk);
                        }

                    } catch (IOException e) {
                        System.err.println("Client handler error: " + e.getMessage());
                        StringWriter sw = new StringWriter();
                        e.printStackTrace(new PrintWriter(sw));
                    } finally {
                        try {
                            clientSocket.close();
                        } catch (IOException ignored) {
                        }
                    }
                }, "ClientHandler-" + clientSocket.getInetAddress()).start();
            }

            } catch (IOException e) {
                String err = "Server error: " + e.getMessage();
                System.err.println(err);
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));

                System.err.println("Server failed to start. See server.log for details.");

            } finally {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    try { serverSocket.close(); } catch (IOException ignored) {}
                }
            }
        } catch (Throwable t) {
            String err = "Fatal error in main: " + t.getClass().getName() + ": " + t.getMessage();
            System.err.println(err);
        }
    }

    // Server to client file uploading
    private static void serverGET(DataInputStream dis, DataOutputStream dos, Socket clientSocket) throws IOException {
        String imageName = dis.readUTF();
        File toSend = new File(SAVE_DIR + File.separator + imageName);
        System.out.println(SAVE_DIR + File.separator + imageName);
        if (!toSend.exists()) {
            dos.writeUTF("ERROR");
            dos.writeUTF("File not found");
            dos.flush();
        } else {
            dos.writeUTF("OK");
            byte[] bytes = new byte[(int) toSend.length()];
            try (FileInputStream fis = new FileInputStream(toSend)) {
                fis.read(bytes);
            }
            dos.writeInt(bytes.length);
            dos.write(bytes);
            dos.flush();
        }
    }

    // Client to server file uploading
    private static void serverUPLOAD(DataInputStream dis, DataOutputStream dos, Socket clientSocket) throws IOException {
        int fileSize = dis.readInt();
        System.out.println("Expected file size: " + fileSize + " bytes");

        if (fileSize <= 0) {
            System.err.println("Invalid file size: " + fileSize);
            return;
        }

        byte[] imageData = new byte[fileSize];
        dis.readFully(imageData);

        String host = getClientAddress(clientSocket);
        String latestName = SAVE_DIR + File.separator + host + "_screenshot.png";
        try (FileOutputStream fos2 = new FileOutputStream(latestName)) {
            System.out.println("Saved latest: " + latestName);
            fos2.write(imageData);
        }

        System.out.println("Bytes received: " + fileSize);
        dos.writeUTF("OK");
        dos.flush();
    }

    //
    public static String getClientAddress(Socket clientSocket){
        var ip = clientSocket.getLocalAddress().toString();
        return ip.startsWith("/") ? ip.substring(1) : ip;
    }
}

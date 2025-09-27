package com.lyrarmastudio.client.render;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RenderWindow {
    private JFrame frame;
    private JPanel renderPanel;
    private BufferedImage currentFrame;

    public RenderWindow() {
        initializeWindow();
    }

    private void initializeWindow() {
        frame = new JFrame("Screen Sharing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        renderPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentFrame != null) {
                    double scale = calculateScale();
                    int newWidth = (int)(currentFrame.getWidth() * scale);
                    int newHeight = (int)(currentFrame.getHeight() * scale);
                    int x = (getWidth() - newWidth) / 2;
                    int y = (getHeight() - newHeight) / 2;

                    g.drawImage(currentFrame, x, y, newWidth, newHeight, this);
                }
            }
        };

        renderPanel.setBackground(Color.BLACK);
        frame.add(renderPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void updateFrame(BufferedImage newFrame) {
        // Ensure Swing UI updates run on EDT
        javax.swing.SwingUtilities.invokeLater(() -> {
            this.currentFrame = newFrame;
            renderPanel.repaint();
        });
    }

    private double calculateScale() {
        if (currentFrame == null) return 1.0;

        double widthScale = (double) renderPanel.getWidth() / currentFrame.getWidth();
        double heightScale = (double) renderPanel.getHeight() / currentFrame.getHeight();

        return Math.min(widthScale, heightScale);
    }
}
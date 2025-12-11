package com.project.rttracking.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import com.project.rttracking.model.DetectedObject;

public class VideoPanel extends JPanel {
    private BufferedImage image;
    private List<DetectedObject> boxes;

    public VideoPanel() {
        setPreferredSize(new Dimension(640, 480));
        setBackground(Color.DARK_GRAY);
    }

    public synchronized void setImage(BufferedImage img) {
        this.image = img;
        repaint();
    }

    public synchronized void setBoxes(List<DetectedObject> boxes) {
        this.boxes = boxes;
        repaint();
    }

    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null) {
            // Fit image preserving aspect ratio
            int panelW = getWidth(), panelH = getHeight();
            int imgW = image.getWidth(), imgH = image.getHeight();
            double scale = Math.min((double) panelW / imgW, (double) panelH / imgH);
            int drawW = (int) (imgW * scale);
            int drawH = (int) (imgH * scale);
            int x = (panelW - drawW) / 2;
            int y = (panelH - drawH) / 2;
            g.drawImage(image, x, y, drawW, drawH, null);

            if (boxes != null) {
                double sx = (double) drawW / imgW;
                double sy = (double) drawH / imgH;
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                for (var d : boxes) {
                    int bx = x + (int) (d.getX() * sx);
                    int by = y + (int) (d.getY() * sy);
                    int bw = (int) (d.getWidth() * sx);
                    int bh = (int) (d.getHeight() * sy);
                    g.drawRect(bx, by, bw, bh);
                    g.drawString(d.getObjectLabel() + String.format(" (%.2f)", d.getConfidence()), bx, Math.max(by - 4, 12));
                }
            }
        } else {
            // placeholder
            g.setColor(Color.LIGHT_GRAY);
            g.drawString("Video feed not started", 20, 20);
        }
    }
}

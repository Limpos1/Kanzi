package com.kanjistudy.ui;

import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;

/** A JPanel that lets the user draw with the mouse, with an optional faint guide character behind it. */
public class DrawingCanvas extends JPanel {

    private BufferedImage buffer;
    private Graphics2D bufferGraphics;
    private int lastX = -1;
    private int lastY = -1;

    private String guideChar;
    private boolean showGuide = true;

    public DrawingCanvas() {
        setPreferredSize(new Dimension(420, 420));
        setBackground(Color.WHITE);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
                drawDot(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastX = -1;
                lastY = -1;
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastX >= 0) {
                    drawLine(lastX, lastY, e.getX(), e.getY());
                }
                lastX = e.getX();
                lastY = e.getY();
            }
        });
    }

    public void setGuideChar(String guideChar) {
        this.guideChar = guideChar;
        repaint();
    }

    public void setShowGuide(boolean showGuide) {
        this.showGuide = showGuide;
        repaint();
    }

    public void clear() {
        ensureBuffer();
        Composite old = bufferGraphics.getComposite();
        bufferGraphics.setComposite(AlphaComposite.Clear);
        bufferGraphics.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        bufferGraphics.setComposite(old);
        bufferGraphics.setColor(Color.BLACK);
        repaint();
    }

    private void ensureBuffer() {
        int w = Math.max(getWidth(), 1);
        int h = Math.max(getHeight(), 1);
        if (buffer == null || buffer.getWidth() != w || buffer.getHeight() != h) {
            // fully transparent so the grid/guide painted underneath stays visible
            BufferedImage newBuffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = newBuffer.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (buffer != null) {
                g.drawImage(buffer, 0, 0, null);
            }
            buffer = newBuffer;
            bufferGraphics = g;
            bufferGraphics.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            bufferGraphics.setColor(Color.BLACK);
        }
    }

    private void drawDot(int x, int y) {
        ensureBuffer();
        bufferGraphics.fillOval(x - 3, y - 3, 6, 6);
        repaint();
    }

    private void drawLine(int x1, int y1, int x2, int y2) {
        ensureBuffer();
        bufferGraphics.drawLine(x1, y1, x2, y2);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // grid guide (mi-shaped practice grid)
        g2.setColor(new Color(220, 220, 220));
        g2.drawRect(2, 2, w - 5, h - 5);
        g2.drawLine(0, h / 2, w, h / 2);
        g2.drawLine(w / 2, 0, w / 2, h);
        g2.drawLine(0, 0, w, h);
        g2.drawLine(w, 0, 0, h);

        // faint reference character - centered on its actual rendered (ink) bounds,
        // since font ascent/descent metrics are asymmetric for CJK glyphs and would
        // otherwise draw the character noticeably below the true center.
        if (showGuide && guideChar != null && !guideChar.isEmpty()) {
            g2.setColor(new Color(200, 200, 200));
            Font font = new Font("SansSerif", Font.PLAIN, (int) (h * 0.7));
            java.awt.font.GlyphVector glyphVector = font.createGlyphVector(g2.getFontRenderContext(), guideChar);
            java.awt.geom.Rectangle2D visualBounds = glyphVector.getVisualBounds();
            double x = (w - visualBounds.getWidth()) / 2 - visualBounds.getX();
            double y = (h - visualBounds.getHeight()) / 2 - visualBounds.getY();
            g2.drawGlyphVector(glyphVector, (float) x, (float) y);
        }

        ensureBuffer();
        g2.drawImage(buffer, 0, 0, null);
    }
}

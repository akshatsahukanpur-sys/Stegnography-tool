import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Timer;

public class AnimatedButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color currentColor;
    private Timer animTimer;
    private float animProgress = 0f;
    private boolean hovering = false;
    private final int animDuration = 180; // ms
    private final int animInterval = 15; // ms
    private float scale = 1f;
    private final float maxScale = 1.06f;

    public AnimatedButton(String text, Color baseColor, Color hoverColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.currentColor = baseColor;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(contrast(baseColor));

        animTimer = new Timer(animInterval, e -> stepAnimation());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                animTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                animTimer.start();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // quick darken on press
                currentColor = mix(currentColor, Color.BLACK, 0.12f);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                repaint();
            }
        });
    }

    private void stepAnimation() {
        int steps = Math.max(1, animDuration / animInterval);
        float step = 1f / steps;
        if (hovering) {
            animProgress = Math.min(1f, animProgress + step);
            if (animProgress >= 1f) animTimer.stop();
        } else {
            animProgress = Math.max(0f, animProgress - step);
            if (animProgress <= 0f) animTimer.stop();
        }
        currentColor = mix(baseColor, hoverColor, animProgress);
        setForeground(contrast(currentColor));
        // update scale
        scale = 1f + (maxScale - 1f) * animProgress;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        // apply scaling about center
        g2.translate(w / 2.0, h / 2.0);
        g2.scale(scale, scale);
        g2.translate(-w / 2.0, -h / 2.0);

        // glow (outer soft border) based on animProgress
        if (animProgress > 0.02f) {
            Color glow = mix(currentColor, Color.WHITE, 0.25f);
            int glowAlpha = (int) (60 * animProgress);
            g2.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), glowAlpha));
            g2.fillRoundRect(-6, -6, w + 12, h + 12, 20, 20);
        }

        // gradient fill for the button for richer look
        Color top = mix(currentColor, Color.WHITE, 0.12f);
        Color bottom = mix(currentColor, Color.BLACK, 0.06f);
        GradientPaint gp = new GradientPaint(0, 0, top, 0, h, bottom);
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, 14, 14);

        // draw inner highlight
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(2, 2, w - 4, h/2, 12, 12);
        g2.setComposite(AlphaComposite.SrcOver);

        // draw text with subtle shadow
        String text = getText();
        FontMetrics fm = g2.getFontMetrics(getFont());
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        // shadow
        g2.setColor(new Color(0,0,0,100));
        g2.drawString(text, tx, ty + 1);
        // main text
        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(text, tx, ty);
        g2.dispose();
    }

    private Color mix(Color a, Color b, float t) {
        t = Math.min(1f, Math.max(0f, t));
        int r = (int) (a.getRed() * (1 - t) + b.getRed() * t);
        int gr = (int) (a.getGreen() * (1 - t) + b.getGreen() * t);
        int bl = (int) (a.getBlue() * (1 - t) + b.getBlue() * t);
        int alpha = (int) (a.getAlpha() * (1 - t) + b.getAlpha() * t);
        return new Color(r, gr, bl, alpha);
    }

    private Color contrast(Color c) {
        double luminance = (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255;
        return luminance > 0.6 ? Color.BLACK : Color.WHITE;
    }
}

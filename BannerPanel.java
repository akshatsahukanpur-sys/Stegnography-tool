import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class BannerPanel extends JPanel {
    private BufferedImage bgImage;

    public BannerPanel() {
        // Try common locations for the background image. The user-provided image
        // can be placed at "assets/stego_bg.png" next to the project root.
        String[] candidates = new String[] {"assets/stego_bg.png", "stego_bg.png", "assets/banner.png"};
        for (String path : candidates) {
            try {
                File f = new File(path);
                if (f.exists()) {
                    bgImage = ImageIO.read(f);
                    break;
                }
            } catch (IOException ignored) { }
        }

        setPreferredSize(new Dimension(0, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w = getWidth();
        int h = getHeight();
        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, w, h, null);
        } else {
            // dark fallback gradient for secure-theme header
            GradientPaint gp = new GradientPaint(0, 0, new Color(6, 24, 37), 0, h, new Color(12, 48, 68));
            g2.setPaint(gp);
            g2.fillRect(0,0,w, h);
        }

        // overlay: cool blue wash to match accent border
        Color wash = new Color(36, 113, 163, 48);
        g2.setColor(wash);
        g2.fillRect(0, 0, w, h);

        // subtle diagonal stripe texture (light, low-opacity)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
        g2.setColor(new Color(255, 255, 255, 20));
        int spacing = 20;
        // draw thin diagonal stripes by rotating the graphics
        g2.rotate(Math.toRadians(-18), w/2.0, h/2.0);
        for (int x = -h; x < w + h; x += spacing) {
            g2.fillRect(x, -h, 4, h*3);
        }
        // reset transform
        g2.setTransform(new java.awt.geom.AffineTransform());
        g2.setComposite(AlphaComposite.SrcOver);

        // subtle top gloss (soft, slightly bright)
        GradientPaint gloss = new GradientPaint(0, 0, new Color(255,255,255,40), 0, h/2, new Color(255,255,255,0));
        g2.setPaint(gloss);
        g2.fillRect(0,0,w, h/2);

        g2.dispose();
    }
}

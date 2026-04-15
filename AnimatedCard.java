import javax.swing.*;
import java.awt.*;
import javax.swing.Timer;

public class AnimatedCard extends JPanel {
    private float alpha = 0f;
    private int translateY = 18;
    private Timer timer;

    public AnimatedCard(Component content) {
        setLayout(new BorderLayout());
        setOpaque(false);
        add(content, BorderLayout.CENTER);

        int duration = 360; // ms
        int interval = 15;
        int steps = Math.max(1, duration / interval);
        timer = new Timer(interval, e -> {
            alpha = Math.min(1f, alpha + 1f/steps);
            translateY = Math.max(0, translateY - (18 / steps));
            repaint();
            if (alpha >= 1f && translateY <= 0) timer.stop();
        });
    }

    public void startAnimation() {
        alpha = 0f;
        translateY = 18;
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // translate and composite per current animation state
        g2.translate(0, translateY);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        super.paintComponent(g2);
        g2.dispose();
    }
}

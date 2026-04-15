import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Utility class for image handling and UI components
 */
public class ImageUtils {
    
    /**
     * Scales an image to fit within max dimensions while maintaining aspect ratio
     * @param image original image
     * @param maxWidth maximum width
     * @param maxHeight maximum height
     * @return scaled image
     */
    public static BufferedImage scaleImage(BufferedImage image, int maxWidth, int maxHeight) {
        if (image == null) return null;
        
        double scale = Math.min((double) maxWidth / image.getWidth(),
                              (double) maxHeight / image.getHeight());
        
        int newWidth = (int) (image.getWidth() * scale);
        int newHeight = (int) (image.getHeight() * scale);
        
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = scaledImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.drawImage(image, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return scaledImage;
    }
    
    /**
     * Creates a rounded rectangle icon for modern UI design
     * @param size the size of the icon
     * @param color the color of the background
     * @return ImageIcon with rounded rectangle
     */
    public static Icon createRoundedIcon(int size, Color color) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(color);
        g2d.fillRoundRect(0, 0, size, size, 15, 15);
        
        g2d.dispose();
        return new ImageIcon(image);
    }
    
    /**
     * Creates a gradient background panel
     */
    public static class GradientPanel extends JPanel {
        private Color color1;
        private Color color2;
        
        public GradientPanel(Color color1, Color color2) {
            this.color1 = color1;
            this.color2 = color2;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            GradientPaint gradient = new GradientPaint(0, 0, color1, 
                                                      getWidth(), getHeight(), color2);
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
    
    /**
     * Creates a modern styled button with rounded corners
     */
    public static class ModernButton extends JButton {
        private Color hoverColor;
        private Color pressedColor;
        private boolean isHovered;
        
        public ModernButton(String text, Color background, Color hoverColor) {
            super(text);
            this.hoverColor = hoverColor;
            this.pressedColor = background.darker();
            setBackground(background);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            Color buttonColor = isHovered ? hoverColor : getBackground();
            g2d.setColor(buttonColor);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            
            g2d.setColor(Color.WHITE);
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
            g2d.setFont(getFont());
            g2d.drawString(getText(), x, y);
        }
    }
    
    /**
     * Creates a modern styled text field
     */
    public static class ModernTextField extends JTextField {
        public ModernTextField(int columns) {
            super(columns);
            setBackground(new Color(245, 245, 245));
            setForeground(new Color(50, 50, 50));
            setCaretColor(new Color(70, 130, 180));
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
        }
    }

    /**
     * Card panel with rounded corners and vertical gradient background
     */
    public static class CardPanel extends JPanel {
        private Color startColor;
        private Color endColor;

        public CardPanel(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            setOpaque(false);
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, startColor, 0, h, endColor);
            g2d.setPaint(gp);
            g2d.fillRoundRect(0, 0, w, h, 20, 20);
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Button with a gradient background and rounded corners
     */
    public static class GradientButton extends JButton {
        private Color startColor;
        private Color endColor;
        private boolean isHovered = false;

        public GradientButton(String text, Color startColor, Color endColor) {
            super(text);
            this.startColor = startColor;
            this.endColor = endColor;
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color s = isHovered ? startColor.brighter() : startColor;
            Color e = isHovered ? endColor.brighter() : endColor;
            GradientPaint gp = new GradientPaint(0, 0, s, 0, h, e);
            g2d.setPaint(gp);
            g2d.fillRoundRect(0, 0, w, h, 14, 14);

            // draw text
            g2d.setColor(getForeground());
            FontMetrics fm = g2d.getFontMetrics();
            int x = (w - fm.stringWidth(getText())) / 2;
            int y = ((h - fm.getHeight()) / 2) + fm.getAscent();
            g2d.setFont(getFont());
            g2d.drawString(getText(), x, y);
            g2d.dispose();
        }
    }
}

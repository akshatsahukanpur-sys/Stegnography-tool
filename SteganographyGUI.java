import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.io.IOException;
import java.awt.Image;

/**
 * Steganography GUI — clean implementation integrating visual components
 * and password-protected encode/decode using companion .stego files via StegoUtils.
 */
public class SteganographyGUI extends JFrame {
    private AnimatedCard animatedCard;

    public SteganographyGUI() {
        setTitle("Steganography Toolkit");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        // darker neutral background for a secure, high-contrast look
        root.setBackground(new Color(18, 24, 33));
        // brighten common UI text for visibility on dark backgrounds
        UIManager.put("Label.foreground", new Color(235, 240, 245));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("TextArea.foreground", Color.WHITE);
        UIManager.put("TextArea.caretForeground", Color.WHITE);

        BannerPanel header = new BannerPanel();
        header.setLayout(new FlowLayout(FlowLayout.LEFT));
        header.setPreferredSize(new Dimension(0, 120));
        header.setBackground(new Color(10, 44, 64));
        header.setOpaque(true);
        JLabel title = new JLabel("\uD83D\uDD12 Steganography Toolkit"); // lock icon + title
        title.setForeground(new Color(235, 240, 245));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        header.add(title);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 18)); 
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        center.add(new EncodePanel());
        center.add(new DecodePanel());

        JPanel paintedCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                // soft shadow
                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(8, 12, w - 16, h - 24, 22, 22);
                // main card - dark neutral
                g2.setColor(new Color(20, 30, 40));
                g2.fillRoundRect(0, 0, w - 20, h - 28, 22, 22);
                // subtle accent border to convey security
                g2.setColor(new Color(36, 113, 163));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 22, h - 30, 20, 20);
                g2.dispose();
            }
        };
        paintedCard.setOpaque(false);
        paintedCard.add(center, BorderLayout.CENTER);

        animatedCard = new AnimatedCard(paintedCard);
        animatedCard.setOpaque(false);
        root.add(animatedCard, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(new JLabel("© 2026"));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    public void startEntryAnimation() {
        if (animatedCard != null) animatedCard.startAnimation();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SteganographyGUI g = new SteganographyGUI();
            g.setVisible(true);
            g.startEntryAnimation();
        });
    }

    static class EncodePanel extends JPanel {
        private final JTextArea messageArea = new JTextArea(10, 20);
        private final JLabel previewLabel = new JLabel("No image selected", SwingConstants.CENTER);

        public EncodePanel() {
            setLayout(new BorderLayout(10, 10));
            javax.swing.border.TitledBorder tb = (javax.swing.border.TitledBorder) BorderFactory.createTitledBorder("Encode");
            tb.setTitleColor(new Color(135, 206, 235));
            tb.setTitleFont(tb.getTitleFont().deriveFont(Font.BOLD, 14f));
            setBorder(tb);

            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            // darker, high-contrast editor
            messageArea.setBackground(new Color(30, 40, 50));
            messageArea.setForeground(Color.WHITE);
            messageArea.setCaretColor(Color.WHITE);
            add(new JScrollPane(messageArea), BorderLayout.CENTER);

            // preview area at top
            previewLabel.setPreferredSize(new Dimension(340, 180));
            previewLabel.setBorder(BorderFactory.createLineBorder(new Color(60, 90, 120), 2));
            previewLabel.setOpaque(true);
            previewLabel.setBackground(new Color(24, 32, 38));
            previewLabel.setForeground(new Color(235, 240, 245));
            add(previewLabel, BorderLayout.NORTH);

            AnimatedButton btn = new AnimatedButton("Select Image & Encode", new Color(52, 152, 219), new Color(41, 128, 185));
            btn.setPreferredSize(new Dimension(220, 44));
            btn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    String message = messageArea.getText();
                     if (message == null || message.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(EncodePanel.this, "Please enter a message to encode.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // First pick the source image to embed into
                    JFileChooser open = new JFileChooser();
                    int or = open.showOpenDialog(EncodePanel.this);
                    if (or != JFileChooser.APPROVE_OPTION) return;
                    File src = open.getSelectedFile();

                    // show preview of chosen source
                    loadPreview(src);

                    // Then pick where to save the output PNG (default name suggested)
                    JFileChooser save = new JFileChooser();
                    save.setSelectedFile(new File(src.getParentFile(), src.getName()));
                    int sr = save.showSaveDialog(EncodePanel.this);
                    if (sr != JFileChooser.APPROVE_OPTION) return;
                    File dst = save.getSelectedFile();

                    // ask for optional password
                    JPasswordField pwd1 = new JPasswordField();
                    JPasswordField pwd2 = new JPasswordField();
                    Object[] fields = {"Password (leave empty for none):", pwd1, "Confirm Password:", pwd2};
                    int ok = JOptionPane.showConfirmDialog(EncodePanel.this, fields, "Set Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (ok != JOptionPane.OK_OPTION) return;
                    String p1 = new String(pwd1.getPassword());
                    String p2 = new String(pwd2.getPassword());
                    if (!p1.equals(p2)) {
                        JOptionPane.showMessageDialog(EncodePanel.this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try {
                        // embed into PNG (dst will be PNG)
                        StegoUtils.embedMessageInImage(src, dst, message, p1);
                        JOptionPane.showMessageDialog(EncodePanel.this, "✓ Message embedded and saved to: " + dst.getName(), "Success", JOptionPane.INFORMATION_MESSAGE);
                        // show preview of saved file
                        loadPreview(dst);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(EncodePanel.this, "Error embedding message: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.setOpaque(false);
            south.add(btn);
            add(south, BorderLayout.SOUTH);
        }

        private void loadPreview(File f) {
            if (f == null) return;
            try {
                BufferedImage img = ImageIO.read(f);
                if (img == null) {
                    previewLabel.setIcon(null);
                    previewLabel.setText("Cannot preview this file");
                    return;
                }
                int pw = previewLabel.getPreferredSize().width;
                int ph = previewLabel.getPreferredSize().height;
                Image scaled = img.getScaledInstance(pw, ph, Image.SCALE_SMOOTH);
                previewLabel.setIcon(new ImageIcon(scaled));
                previewLabel.setText(null);
                repaint();
            } catch (IOException ex) {
                previewLabel.setIcon(null);
                previewLabel.setText("Error loading image");
            }
        }
    }

    static class DecodePanel extends JPanel {
        private final JTextArea outputArea = new JTextArea(10, 20);
        private final JLabel previewLabel = new JLabel("No image selected", SwingConstants.CENTER);

        public DecodePanel() {
            setLayout(new BorderLayout(10, 10));
            javax.swing.border.TitledBorder tb = (javax.swing.border.TitledBorder) BorderFactory.createTitledBorder("Decode");
            tb.setTitleColor(new Color(135, 206, 185));
            tb.setTitleFont(tb.getTitleFont().deriveFont(Font.BOLD, 14f));
            setBorder(tb);

            outputArea.setEditable(false);
            outputArea.setLineWrap(true);
            outputArea.setWrapStyleWord(true);
            // darker output area for readability
            outputArea.setBackground(new Color(30, 40, 50));
            outputArea.setForeground(Color.WHITE);
            outputArea.setCaretColor(Color.WHITE);
            add(new JScrollPane(outputArea), BorderLayout.CENTER);

            // preview area at top
            previewLabel.setPreferredSize(new Dimension(340, 180));
            previewLabel.setBorder(BorderFactory.createLineBorder(new Color(60,90,120), 2));
            previewLabel.setOpaque(true);
            previewLabel.setBackground(new Color(24, 32, 38));
            previewLabel.setForeground(new Color(235, 240, 245));
            add(previewLabel, BorderLayout.NORTH);

            AnimatedButton btn = new AnimatedButton("Select Image & Decode", new Color(46, 204, 113), new Color(39, 174, 96));
            btn.setPreferredSize(new Dimension(220, 44));
            btn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JFileChooser fc = new JFileChooser();
                    int r = fc.showOpenDialog(DecodePanel.this);
                    if (r != JFileChooser.APPROVE_OPTION) return;
                    File target = fc.getSelectedFile();

                    // show preview first
                    loadPreview(target);

                    int proceed = JOptionPane.showConfirmDialog(DecodePanel.this, "Preview shown — decode now?", "Decode Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                    if (proceed != JOptionPane.YES_OPTION) return;

                    try {
                        StegoUtils.StegoData sd = null;
                        // prefer embedded PNG metadata
                        try {
                            sd = StegoUtils.readMessageFromImage(target);
                        } catch (Exception ex) {
                            // ignore and try companion file
                        }
                        if (sd == null) {
                            sd = StegoUtils.readStego(target);
                        }

                        if (sd == null) {
                            JOptionPane.showMessageDialog(DecodePanel.this, "No hidden message found for this image.", "No Message", JOptionPane.INFORMATION_MESSAGE);
                            outputArea.setText("");
                            return;
                        }

                        if (sd.passwordHash == null || sd.passwordHash.isEmpty()) {
                            outputArea.setText(sd.message);
                            JOptionPane.showMessageDialog(DecodePanel.this, "Message decoded", "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            boolean okPassword = false;
                            int attempts = 0;
                            while (!okPassword && attempts < 3) {
                                JPasswordField pwd = new JPasswordField();
                                int choice = JOptionPane.showConfirmDialog(DecodePanel.this, pwd, "Enter password to decode:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                                if (choice != JOptionPane.OK_OPTION) break;
                                String provided = new String(pwd.getPassword());
                                String hash = StegoUtils.sha256Hex(provided);
                                if (hash.equals(sd.passwordHash)) {
                                    okPassword = true;
                                    outputArea.setText(sd.message);
                                    JOptionPane.showMessageDialog(DecodePanel.this, "Password verified. Message shown.", "Success", JOptionPane.INFORMATION_MESSAGE);
                                } else {
                                    attempts++;
                                    JOptionPane.showMessageDialog(DecodePanel.this, "Incorrect password. Attempts left: " + (3 - attempts), "Invalid", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                            if (!okPassword) outputArea.setText("");
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(DecodePanel.this, "Error decoding: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.setOpaque(false);
            south.add(btn);
            add(south, BorderLayout.SOUTH);
        }

        private void loadPreview(File f) {
            if (f == null) return;
            try {
                BufferedImage img = ImageIO.read(f);
                if (img == null) {
                    previewLabel.setIcon(null);
                    previewLabel.setText("Cannot preview this file");
                    return;
                }
                int pw = previewLabel.getPreferredSize().width;
                int ph = previewLabel.getPreferredSize().height;
                Image scaled = img.getScaledInstance(pw, ph, Image.SCALE_SMOOTH);
                previewLabel.setIcon(new ImageIcon(scaled));
                previewLabel.setText(null);
                repaint();
            } catch (IOException ex) {
                previewLabel.setIcon(null);
                previewLabel.setText("Error loading image");
            }
        }
    }
}

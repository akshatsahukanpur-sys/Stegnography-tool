import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Base64;
import javax.imageio.*;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;


public class StegoUtils {
    public static class StegoData {
        public String passwordHash;
        public String message;
    }

    public static void writeStego(File imageFile, String message, String password) throws Exception {
        File dir = imageFile.getParentFile();
        String base = imageFile.getName();
        File out = new File(dir, base + ".stego");

        String hash = (password == null || password.isEmpty()) ? "" : sha256(password);
        String encoded = Base64.getEncoder().encodeToString(message.getBytes(StandardCharsets.UTF_8));
        String content = hash + "\n" + encoded;
        Files.write(out.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    public static StegoData readStego(File imageFile) throws Exception {
        File dir = imageFile.getParentFile();
        String base = imageFile.getName();
        File f = new File(dir, base + ".stego");
        if (!f.exists()) return null;
        java.util.List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
        if (lines.isEmpty()) return null;
        StegoData sd = new StegoData();
        sd.passwordHash = lines.get(0).trim();
        String b64 = (lines.size() > 1) ? lines.get(1) : "";
        byte[] decoded = Base64.getDecoder().decode(b64);
        sd.message = new String(decoded, StandardCharsets.UTF_8);
        return sd;
    }

    // --- New: embed message into PNG tEXt chunks and read them back ---
    public static void embedMessageInImage(File srcImage, File dstImage, String message, String password) throws Exception {
        BufferedImage img = ImageIO.read(srcImage);
        if (img == null) throw new IllegalArgumentException("Unsupported image or cannot read: " + srcImage);

        ImageWriter writer = ImageIO.getImageWritersByFormatName("png").next();
        ImageWriteParam writeParam = writer.getDefaultWriteParam();
        ImageTypeSpecifier typeSpecifier = ImageTypeSpecifier.createFromRenderedImage(img);
        IIOMetadata metadata = writer.getDefaultImageMetadata(typeSpecifier, writeParam);
        String metaFormat = "javax_imageio_png_1.0";

        IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(metaFormat);
        IIOMetadataNode textNode = getChildNode(root, "tEXt");
        if (textNode == null) {
            textNode = new IIOMetadataNode("tEXt");
            root.appendChild(textNode);
        }

        IIOMetadataNode entryMsg = new IIOMetadataNode("tEXtEntry");
        entryMsg.setAttribute("keyword", "stego-message");
        entryMsg.setAttribute("value", Base64.getEncoder().encodeToString(message.getBytes(StandardCharsets.UTF_8)));
        textNode.appendChild(entryMsg);

        IIOMetadataNode entryPwd = new IIOMetadataNode("tEXtEntry");
        entryPwd.setAttribute("keyword", "stego-password");
        entryPwd.setAttribute("value", (password == null || password.isEmpty()) ? "" : sha256(password));
        textNode.appendChild(entryPwd);

        metadata.setFromTree(metaFormat, root);

        try (ImageOutputStream ios = ImageIO.createImageOutputStream(dstImage)) {
            writer.setOutput(ios);
            writer.write(metadata, new IIOImage(img, null, metadata), writeParam);
        } finally {
            writer.dispose();
        }
    }

    public static StegoData readMessageFromImage(File imgFile) throws Exception {
        try (ImageInputStream iis = ImageIO.createImageInputStream(imgFile)) {
            ImageReader reader = ImageIO.getImageReaders(iis).next();
            reader.setInput(iis);
            IIOMetadata metadata = reader.getImageMetadata(0);
            String metaFormat = "javax_imageio_png_1.0";
            IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(metaFormat);
            IIOMetadataNode textNode = getChildNode(root, "tEXt");
            if (textNode == null) return null;

            StegoData sd = new StegoData();
            for (int i = 0; i < textNode.getLength(); i++) {
                IIOMetadataNode entry = (IIOMetadataNode) textNode.item(i);
                String key = entry.getAttribute("keyword");
                String value = entry.getAttribute("value");
                if ("stego-message".equals(key)) {
                    byte[] decoded = Base64.getDecoder().decode(value);
                    sd.message = new String(decoded, StandardCharsets.UTF_8);
                } else if ("stego-password".equals(key)) {
                    sd.passwordHash = value;
                }
            }
            return (sd.message == null && (sd.passwordHash == null || sd.passwordHash.isEmpty())) ? null : sd;
        }
    }

    private static IIOMetadataNode getChildNode(IIOMetadataNode n, String name) {
        for (int i = 0; i < n.getLength(); i++) {
            if (n.item(i) instanceof IIOMetadataNode) {
                IIOMetadataNode child = (IIOMetadataNode) n.item(i);
                if (name.equals(child.getNodeName())) return child;
            }
        }
        return null;
    }

    private static String sha256(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    // public wrapper for GUI code
    public static String sha256Hex(String s) {
        try {
            return sha256(s);
        } catch (Exception ex) {
            return "";
        }
    }
}

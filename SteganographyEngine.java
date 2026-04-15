import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.security.MessageDigest;

/**
 * Core steganography engine for encoding and decoding hidden messages in images
 * Uses Least Significant Bit (LSB) steganography technique with optional password protection
 */
public class SteganographyEngine {
    
    /**
     * Encodes a message into an image using LSB steganography
     * @param originalImage the source image
     * @param message the text message to hide
     * @return encoded image with hidden message
     */
    public static BufferedImage encodeMessage(BufferedImage originalImage, String message) {
        return encodeMessage(originalImage, message, "");
    }
    
    /**
     * Encodes a password-protected message into an image
     * @param originalImage the source image
     * @param message the text message to hide
     * @param password optional password for protection (empty string for no password)
     * @return encoded image with hidden message
     */
    public static BufferedImage encodeMessage(BufferedImage originalImage, String message, String password) {
        if (originalImage == null || message == null || message.isEmpty()) {
            throw new IllegalArgumentException("Image and message cannot be null or empty");
        }
        
        // Create message with password hash if password is provided
        String fullData = message;
        if (password != null && !password.isEmpty()) {
            String passwordHash = generatePasswordHash(password);
            fullData = "PWD:" + passwordHash + "|" + message;
        }
        
        // Check if image has enough capacity
        int maxCapacity = (originalImage.getWidth() * originalImage.getHeight() * 3) / 8;
        if (fullData.length() > maxCapacity) {
            throw new IllegalArgumentException("Message too long for this image. Max capacity: " + maxCapacity + " characters");
        }
        
        BufferedImage encodedImage = new BufferedImage(
            originalImage.getWidth(),
            originalImage.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );
        
        // Prepare message with length prefix for decoding
        String lengthPrefix = String.format("%08d", fullData.length());
        String dataToEncode = lengthPrefix + fullData;
        byte[] messageBytes = dataToEncode.getBytes();
        
        int bitIndex = 0;
        int byteIndex = 0;
        
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                int pixel = originalImage.getRGB(x, y);
                
                // Extract RGB components
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;
                
                // Encode bits into LSB of RGB components
                if (byteIndex < messageBytes.length) {
                    byte currentByte = messageBytes[byteIndex];
                    
                    // Extract bit from message byte
                    int bit = (currentByte >> (7 - bitIndex)) & 1;
                    
                    // Encode into red channel LSB
                    red = (red & 0xFE) | bit;
                    bitIndex++;
                    
                    if (bitIndex == 8) {
                        bitIndex = 0;
                        byteIndex++;
                    }
                    
                    if (byteIndex < messageBytes.length) {
                        currentByte = messageBytes[byteIndex];
                        bit = (currentByte >> (7 - bitIndex)) & 1;
                        green = (green & 0xFE) | bit;
                        bitIndex++;
                        
                        if (bitIndex == 8) {
                            bitIndex = 0;
                            byteIndex++;
                        }
                    }
                    
                    if (byteIndex < messageBytes.length) {
                        currentByte = messageBytes[byteIndex];
                        bit = (currentByte >> (7 - bitIndex)) & 1;
                        blue = (blue & 0xFE) | bit;
                        bitIndex++;
                        
                        if (bitIndex == 8) {
                            bitIndex = 0;
                            byteIndex++;
                        }
                    }
                }
                
                // Reconstruct pixel with modified LSBs
                int newPixel = (red << 16) | (green << 8) | blue;
                encodedImage.setRGB(x, y, newPixel);
            }
        }
        
        return encodedImage;
    }
    
    /**
     * Decodes a hidden message from an image
     * @param encodedImage the image containing hidden message
     * @return decoded text message (may contain password data)
     */
    public static String decodeMessage(BufferedImage encodedImage) {
        if (encodedImage == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        
        StringBuilder binaryString = new StringBuilder();
        int bitCount = 0;
        int charCount = 0;
        int messageLength = -1;
        
        outer:
        for (int y = 0; y < encodedImage.getHeight(); y++) {
            for (int x = 0; x < encodedImage.getWidth(); x++) {
                int pixel = encodedImage.getRGB(x, y);
                
                // Extract RGB components
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;
                
                // Extract LSBs
                int[] lsbs = {red & 1, green & 1, blue & 1};
                
                for (int lsb : lsbs) {
                    binaryString.append(lsb);
                    bitCount++;
                    
                    // First 32 bits contain message length
                    if (bitCount % 8 == 0) {
                        String byteString = binaryString.substring(binaryString.length() - 8);
                        int byteValue = Integer.parseInt(byteString, 2);
                        
                        if (messageLength == -1 && charCount == 0) {
                            // Read length from first byte (we read 4 bytes = 32 bits for length)
                            if (charCount < 4) {
                                charCount++;
                            }
                            if (charCount == 4) {
                                // Parse 32-bit length
                                String lengthBits = binaryString.substring(0, 32);
                                messageLength = Integer.parseInt(lengthBits, 2);
                                charCount = 0;
                                binaryString = new StringBuilder();
                                bitCount = 0;
                            }
                        } else if (messageLength != -1) {
                            charCount++;
                            if (charCount >= messageLength) {
                                break outer;
                            }
                        }
                    }
                }
            }
        }
        
        // Convert binary to string
        StringBuilder decodedMessage = new StringBuilder();
        for (int i = 0; i < binaryString.length(); i += 8) {
            if (i + 8 <= binaryString.length()) {
                String byteString = binaryString.substring(i, i + 8);
                int byteValue = Integer.parseInt(byteString, 2);
                decodedMessage.append((char) byteValue);
            }
        }
        
        return decodedMessage.toString();
    }
    
    /**
     * Checks if decoded data is password protected
     * @param decodedData the decoded data from image
     * @return true if password protected
     */
    public static boolean isPasswordProtected(String decodedData) {
        return decodedData.startsWith("PWD:");
    }
    
    /**
     * Validates password and extracts the actual message
     * @param decodedData the decoded data from image
     * @param password the password to validate
     * @return the actual message if password is correct, null if incorrect
     */
    public static String validatePassword(String decodedData, String password) {
        if (!isPasswordProtected(decodedData)) {
            return decodedData;
        }
        
        try {
            int separatorIndex = decodedData.indexOf("|");
            if (separatorIndex == -1) {
                return null;
            }
            
            String storedHash = decodedData.substring(4, separatorIndex);
            String message = decodedData.substring(separatorIndex + 1);
            String providedHash = generatePasswordHash(password);
            
            if (storedHash.equals(providedHash)) {
                return message;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Generates a hash of the password for storage
     * @param password the password to hash
     * @return hashed password
     */
    private static String generatePasswordHash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] messageDigest = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    
    /**
     * Saves a buffered image to file
     * @param image the image to save
     * @param outputPath the output file path
     * @return true if save was successful
     */
    public static boolean saveImage(BufferedImage image, String outputPath) {
        try {
            File outputFile = new File(outputPath);
            String extension = outputPath.substring(outputPath.lastIndexOf(".") + 1);
            return ImageIO.write(image, extension, outputFile);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Loads an image from file
     * @param imagePath the path to the image
     * @return BufferedImage object
     */
    public static BufferedImage loadImage(String imagePath) {
        try {
            return ImageIO.read(new File(imagePath));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

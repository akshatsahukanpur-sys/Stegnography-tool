# Steganography GUI Tool

An advanced Java-based GUI application for hiding and retrieving secret messages within images using LSB (Least Significant Bit) steganography.

## Features

✨ **Core Functionality:**
- **Encode Messages**: Hide text messages within images using advanced LSB encryption
- **Decode Messages**: Extract hidden messages from encoded images
- **Image Preview**: Real-time image preview and thumbnail display
- **File Management**: Load and save images in multiple formats (PNG, JPG, BMP, GIF)

🎨 **Advanced Design & Graphics:**
- Modern gradient-based header with professional styling
- Rounded button designs with hover effects
- Smooth color transitions and modern UI elements
- Responsive layout with intuitive tabbed interface
- Real-time character counter for message input
- Custom styled text fields and components

🔒 **Security:**
- LSB (Least Significant Bit) steganography algorithm
- Message length prefix for accurate decoding
- Support for large messages (up to image capacity)
- No quality loss in encoded images

## Project Structure

```
SteganographyGUI/
├── SteganographyGUI.java      # Main GUI application and panels
├── SteganographyEngine.java   # Core encoding/decoding engine
├── ImageUtils.java            # Image utilities and custom UI components
└── README.md                  # This file
```

## How It Works

### Encoding (Encode Message Tab)
1. Click "Select Image" to choose a source image
2. Enter your secret message in the text area
3. Click "Encode & Save" to embed the message
4. Select location to save the encoded image

### Decoding (Decode Message Tab)
1. Click "Select Image" to choose an encoded image
2. Click "Decode Message" to extract the hidden text
3. The message will appear in the text area
4. Use "Copy Text" to copy the message to clipboard

## Technical Details

### LSB Steganography
- Encodes message bits into the least significant bits of RGB color channels
- Each pixel can store up to 3 bits (one per color channel)
- Message capacity = (image_width × image_height × 3) ÷ 8 bytes
- First 32 bits store the message length for accurate decoding

### Supported Image Formats
- PNG (recommended for lossless quality)
- JPEG
- BMP
- GIF

## Compilation & Execution

### Compile:
```bash
javac SteganographyEngine.java ImageUtils.java SteganographyGUI.java
```

### Run:
```bash
java SteganographyGUI
```

## System Requirements
- Java 8 or higher
- Minimum 500MB RAM
- Windows/Mac/Linux with Swing support

## UI Components

- **Modern Button**: Custom buttons with rounded corners and hover effects
- **Gradient Panel**: Beautiful gradient backgrounds for headers
- **Modern Text Field**: Styled input fields with borders and padding
- **Image Preview**: Real-time image thumbnails with scaling

## Example Use Cases

📧 **Secure Communication**: Send hidden messages within innocent-looking images
📸 **Digital Art**: Embed watermarks or signatures in artwork
🔐 **Data Protection**: Hide sensitive information within public documents
🎁 **Easter Eggs**: Embed hidden messages in shared images

## Important Notes

- Larger images can store longer messages
- PNG format preserves image quality better than JPEG for encoded images
- Messages are stored sequentially in pixel order (left-to-right, top-to-bottom)
- Always keep the original image if you need to decode messages later

## Performance

- Encoding/Decoding speed depends on image size
- Average processing time: < 2 seconds for typical images
- Memory usage: Proportional to image dimensions

## Future Enhancements

- Audio steganography support
- Video steganography
- Encryption layers for added security
- Batch processing capability
- Message compression support
- Undo/Redo functionality

---

**Created**: January 2025  
**Version**: 1.0  
**License**: Open Source

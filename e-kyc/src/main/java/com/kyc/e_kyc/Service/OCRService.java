//package com.kyc.e_kyc.Service;
//
//import net.sourceforge.tess4j.ITesseract;
//import net.sourceforge.tess4j.Tesseract;
//import org.apache.pdfbox.pdmodel.PDDocument;
//import org.apache.pdfbox.text.PDFTextStripper;
//import org.apache.pdfbox.rendering.PDFRenderer;
//import org.springframework.stereotype.Service;
//
//import javax.imageio.ImageIO;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.nio.file.Files;
//import java.nio.file.Path;
//
//@Service
//public class OCRService {
//
//    private final ITesseract tesseract;
//
//    public OCRService() {
//        this.tesseract = new Tesseract();
//        this.tesseract.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
//        this.tesseract.setLanguage("eng");
//    }
//
//    public String extractText(String filePath) {
//        File file = new File(filePath);
//
//        try {
//            Path path = Path.of(filePath);
//            String mimeType = Files.probeContentType(path);
//
//            System.out.println("📄 File MIME Type: " + mimeType);
//
//            if (mimeType != null && mimeType.equals("application/pdf")) {
//                return extractFromPDF(file);
//            }
//            else if (mimeType != null && mimeType.startsWith("image/")) {
//                return extractFromImage(file);
//            }
//            else {
//                throw new RuntimeException("❌ Unsupported file format: " + mimeType);
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("OCR failed: " + e.getMessage(), e);
//        }
//    }
//
//    private String extractFromPDF(File pdfFile) throws Exception {
//        PDDocument document = PDDocument.load(pdfFile);
//        String extractedText = "";
//
//        try {
//            System.out.println("Trying direct PDF text extraction...");
//            PDFTextStripper stripper = new PDFTextStripper();
//            extractedText = stripper.getText(document).trim();
//        } catch (Exception ignored) {}
//
//        if (extractedText.isBlank()) {
//            System.out.println("📌 PDF seems scanned → Running OCR page-by-page!");
//            extractedText = extractFromScannedPDF(document);
//        } else {
//            System.out.println("✅ Direct PDF extraction successful");
//        }
//
//        document.close();
//        return extractedText;
//    }
//
//    private String extractFromScannedPDF(PDDocument document) throws Exception {
//        PDFRenderer renderer = new PDFRenderer(document);
//        StringBuilder extractedText = new StringBuilder();
//
//        for (int i = 0; i < document.getNumberOfPages(); i++) {
//            BufferedImage image = renderer.renderImageWithDPI(i, 300);
//            extractedText.append(tesseract.doOCR(image)).append("\n\n");
//        }
//        return extractedText.toString();
//    }
//
//    private String extractFromImage(File imageFile) throws Exception {
//        BufferedImage image = ImageIO.read(imageFile);
//        if (image == null) throw new RuntimeException("❌ Invalid image format");
//
//        System.out.println("🖼️ Running OCR on image...");
//        return tesseract.doOCR(image);
//    }
//}

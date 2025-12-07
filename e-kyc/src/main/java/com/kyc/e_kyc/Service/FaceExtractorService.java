package com.kyc.e_kyc.Service;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Rect;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.*;

import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URL;

@Service
public class FaceExtractorService {

    private final CascadeClassifier faceDetector;

    public FaceExtractorService() {
        try {
            File xml = new org.springframework.core.io.ClassPathResource(
                    "haarcascade_frontalface_default.xml"
            ).getFile();

            faceDetector = new CascadeClassifier(xml.getAbsolutePath());

            if (faceDetector.empty()) {
                throw new RuntimeException("Failed to load Haarcascade classifier!");
            }

            System.out.println("✔ Haarcascade loaded: " + xml.getAbsolutePath());

        } catch (Exception e) {
            throw new RuntimeException("❌ Haarcascade XML not found in classpath!", e);
        }
    }


    public String extractFace(File inputFile, String outputPath) {

        Mat img = imread(inputFile.getAbsolutePath());

        if (img.empty()) {
            System.out.println("❌ Failed to read image!");
            return null;
        }

        Mat gray = new Mat();
        cvtColor(img, gray, COLOR_BGR2GRAY);

        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(gray, faces);

        if (faces.size() == 0) {
            System.out.println("⚠ No face detected!");
            return null;
        }

        Rect faceRect = faces.get(0);
        Mat face = new Mat(img, faceRect);

        boolean saved = imwrite(outputPath, face);

        if (!saved) {
            System.out.println("❌ Failed to save face!");
            return null;
        }

        System.out.println("✔ Face saved to: " + outputPath);
        return outputPath;
    }
}

package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.FaceMatchResponse;
import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.FloatPointer;
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FaceMatchingService {

    @Autowired
    private KycDetailsService kycService;

    private static final int FACE_SIZE = 128;
    private static final double MATCH_THRESHOLD = 0.65; // 65% similarity required

    public FaceMatchResponse matchFaces() {
        var aadhaarOpt = kycService.getAadhaarDetails();
        var panOpt = kycService.getPanDetails();

        FaceMatchResponse response = new FaceMatchResponse();

        if (aadhaarOpt.isEmpty() || panOpt.isEmpty()) {
            response.setMatched(false);
            response.setMessage("❌ Aadhaar & PAN must be uploaded first");
            return response;
        }

        String aadhaarPath = aadhaarOpt.get().getPhotoPath();
        String panPath = panOpt.get().getPhotoPath();

        if (aadhaarPath == null || panPath == null) {
            response.setMatched(false);
            response.setMessage("❌ Missing extracted face images");
            return response;
        }

        Mat img1 = null;
        Mat img2 = null;
        Mat gray1 = null;
        Mat gray2 = null;

        try {
            // Load images
            img1 = opencv_imgcodecs.imread(aadhaarPath);
            img2 = opencv_imgcodecs.imread(panPath);

            if (img1.empty() || img2.empty()) {
                response.setMatched(false);
                response.setMessage("❌ Cannot load face images");
                return response;
            }

            // Preprocess and normalize both images
            Mat processed1 = preprocessFace(img1);
            Mat processed2 = preprocessFace(img2);

            // Convert to grayscale for better feature comparison
            gray1 = new Mat();
            gray2 = new Mat();
            opencv_imgproc.cvtColor(processed1, gray1, opencv_imgproc.COLOR_BGR2GRAY);
            opencv_imgproc.cvtColor(processed2, gray2, opencv_imgproc.COLOR_BGR2GRAY);

            // Apply histogram equalization for lighting normalization
            opencv_imgproc.equalizeHist(gray1, gray1);
            opencv_imgproc.equalizeHist(gray2, gray2);

            // Calculate multiple similarity metrics for better accuracy
            double structuralSimilarity = calculateSSIM(gray1, gray2);
            double histogramSimilarity = calculateHistogramSimilarity(gray1, gray2);
            double templateSimilarity = calculateTemplateSimilarity(gray1, gray2);

            // Weighted combination of metrics
            double finalScore = (structuralSimilarity * 0.5) +
                    (histogramSimilarity * 0.3) +
                    (templateSimilarity * 0.2);

            System.out.println("📊 Structural Similarity: " + String.format("%.2f%%", structuralSimilarity * 100));
            System.out.println("📊 Histogram Similarity: " + String.format("%.2f%%", histogramSimilarity * 100));
            System.out.println("📊 Template Similarity: " + String.format("%.2f%%", templateSimilarity * 100));
            System.out.println("✨ Final Face Similarity Score: " + String.format("%.2f%%", finalScore * 100));

            double scorePercentage = finalScore * 100;
            response.setScore(scorePercentage);
            response.setMatched(finalScore >= MATCH_THRESHOLD);
            response.setMessage(finalScore >= MATCH_THRESHOLD ?
                    "✔ Face Match Successful (" + String.format("%.1f%%", scorePercentage) + ")" :
                    "❌ Face Match Failed (" + String.format("%.1f%%", scorePercentage) + ")");

            // Release resources
            processed1.release();
            processed2.release();

        } catch (Exception e) {
            response.setMatched(false);
            response.setMessage("❌ Error during face matching: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up OpenCV resources to prevent memory leaks
            if (img1 != null && !img1.isNull()) img1.release();
            if (img2 != null && !img2.isNull()) img2.release();
            if (gray1 != null && !gray1.isNull()) gray1.release();
            if (gray2 != null && !gray2.isNull()) gray2.release();
        }

        return response;
    }

    /**
     * Preprocess face image: resize, normalize, denoise
     */
    private Mat preprocessFace(Mat img) {
        Mat processed = new Mat();

        // Resize to standard size
        opencv_imgproc.resize(img, processed, new Size(FACE_SIZE, FACE_SIZE));

        // Apply Gaussian blur to reduce noise
        opencv_imgproc.GaussianBlur(processed, processed, new Size(3, 3), 0);

        return processed;
    }

    /**
     * Calculate Structural Similarity Index (simplified SSIM)
     * Compares pixel-level differences between images
     */
    private double calculateSSIM(Mat img1, Mat img2) {
        Mat diff = new Mat();

        try {
            // Calculate absolute difference
            opencv_core.absdiff(img1, img2, diff);

            // Calculate mean difference
            Scalar meanDiff = opencv_core.mean(diff);
            double avgDiff = meanDiff.get(0);

            // Normalize: lower difference = higher similarity
            double similarity = 1.0 - (avgDiff / 255.0);

            return Math.max(0.0, Math.min(1.0, similarity));

        } finally {
            if (diff != null && !diff.isNull()) {
                diff.release();
            }
        }
    }

    /**
     * Calculate histogram-based similarity
     * Compares intensity distribution patterns
     */
    private double calculateHistogramSimilarity(Mat img1, Mat img2) {
        Mat hist1 = new Mat();
        Mat hist2 = new Mat();

        try {
            int[] histSize = {256};
            float[] ranges = {0, 256};
            int[] channels = {0};

            // Calculate histogram for first image
            opencv_imgproc.calcHist(
                    new MatVector(img1),
                    new IntPointer(channels),
                    new Mat(),
                    hist1,
                    new IntPointer(histSize),
                    new FloatPointer(ranges),
                    true
            );

            // Calculate histogram for second image
            opencv_imgproc.calcHist(
                    new MatVector(img2),
                    new IntPointer(channels),
                    new Mat(),
                    hist2,
                    new IntPointer(histSize),
                    new FloatPointer(ranges),
                    true
            );

            // Normalize histograms
            opencv_core.normalize(hist1, hist1, 0, 1, opencv_core.NORM_MINMAX, -1, new Mat());
            opencv_core.normalize(hist2, hist2, 0, 1, opencv_core.NORM_MINMAX, -1, new Mat());

            // Compare using correlation method
            double correlation = opencv_imgproc.compareHist(hist1, hist2, opencv_imgproc.HISTCMP_CORREL);

            // Convert from [-1, 1] to [0, 1]
            double similarity = (correlation + 1.0) / 2.0;

            return Math.max(0.0, Math.min(1.0, similarity));

        } finally {
            if (hist1 != null && !hist1.isNull()) hist1.release();
            if (hist2 != null && !hist2.isNull()) hist2.release();
        }
    }

    /**
     * Calculate template matching similarity
     * Measures how well one image matches as a template of another
     */
    private double calculateTemplateSimilarity(Mat img1, Mat img2) {
        Mat result = new Mat();
        DoublePointer minVal = null;
        DoublePointer maxVal = null;

        try {
            // Perform template matching
            opencv_imgproc.matchTemplate(img1, img2, result, opencv_imgproc.TM_CCOEFF_NORMED);

            // Find min and max values
            minVal = new DoublePointer(1);
            maxVal = new DoublePointer(1);
            opencv_core.minMaxLoc(result, minVal, maxVal, null, null, new Mat());

            double similarity = maxVal.get();

            // Normalize to [0, 1] range
            double normalizedSimilarity = (similarity + 1.0) / 2.0;

            return Math.max(0.0, Math.min(1.0, normalizedSimilarity));

        } finally {
            if (result != null && !result.isNull()) result.release();
            if (minVal != null) minVal.close();
            if (maxVal != null) maxVal.close();
        }
    }
}
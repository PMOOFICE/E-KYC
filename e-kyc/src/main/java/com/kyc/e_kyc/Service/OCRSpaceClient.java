package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.DocumentResponse;
import com.kyc.e_kyc.enums.DocumentType;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class OCRSpaceClient {

    @Value("${ocr.space.api.key}")
    private String apiKey;

    private static final String OCR_URL = "https://api.ocr.space/parse/image";

    public DocumentResponse callOCR(File file, DocumentType docType) {

        String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();

        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(OCR_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("apikey", apiKey);
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

            OutputStream os = conn.getOutputStream();
            PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, "UTF-8"), true);

            // Add language field
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"language\"\r\n\r\n");
            writer.append("eng").append("\r\n");

            // Add file part
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"file\"; filename=\"")
                    .append(file.getName()).append("\"\r\n");
            writer.append("Content-Type: application/octet-stream\r\n\r\n");
            writer.flush();

            FileInputStream fis = new FileInputStream(file);
            byte[] buf = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buf)) != -1) {
                os.write(buf, 0, bytesRead);
            }
            os.flush();
            fis.close();

            writer.append("\r\n").flush();
            writer.append("--").append(boundary).append("--").append("\r\n");
            writer.close();

            int status = conn.getResponseCode();
            System.out.println("OCR API Status: " + status);

            InputStream responseStream =
                    status == 200 ? conn.getInputStream() : conn.getErrorStream();

            BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream));
            StringBuilder resp = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                resp.append(line);
            }
            reader.close();

            System.out.println("API Raw Response: " + resp);

            // Parse JSON
            JSONObject json = new JSONObject(resp.toString());
            JSONArray results = json.getJSONArray("ParsedResults");
            String parsedText = results.getJSONObject(0).getString("ParsedText");
            System.out.println("Extracted Text: " + parsedText);

            // Parse extracted text based on document type
            IDCardParser parser = new IDCardParser();

            DocumentResponse response = new DocumentResponse();
            response.setDocumentType(docType);

            switch (docType) {
<<<<<<< HEAD

=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
                case PAN:
                    response.setDetails(parser.parsePanDetails(parsedText));
                    break;

                case AADHAAR:
                    response.setDetails(parser.parseAadhaarDetails(parsedText));
                    break;

<<<<<<< HEAD
                case SELFIE:
                    // 🔥 Selfie has no OCR data → skip parsing
                    response.setDetails(null);
                    break;

=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
                default:
                    throw new IllegalArgumentException("Unknown document type!");
            }

<<<<<<< HEAD

=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("OCR API failed", e);
        }
    }
}

package com.kyc.e_kyc.Controller;

<<<<<<< HEAD
import com.kyc.e_kyc.Dto.FaceMatchResponse;
import com.kyc.e_kyc.Dto.UserEnteredDetailsDto;
import com.kyc.e_kyc.Entity.Document;
import com.kyc.e_kyc.Service.DocumentService;
import com.kyc.e_kyc.Service.FaceMatchingService;
import com.kyc.e_kyc.Service.KycDetailsService;
import com.kyc.e_kyc.Service.KycMatchingService;
=======
import com.kyc.e_kyc.Dto.UserEnteredDetailsDto;
import com.kyc.e_kyc.Entity.Document;
import com.kyc.e_kyc.Service.DocumentService;
import com.kyc.e_kyc.Service.KycDetailsService;
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
import com.kyc.e_kyc.config.JwtUtil;
import com.kyc.e_kyc.enums.DocumentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

<<<<<<< HEAD
    @Autowired private DocumentService documentService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private KycDetailsService kycDetailsService;
    @Autowired private FaceMatchingService faceMatchingService;
    @Autowired private KycMatchingService identityService;

=======
    @Autowired
    private DocumentService documentService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private KycDetailsService kycDetailsService;
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723

    // =====================================================
    // 📌 1️⃣ DOCUMENT UPLOAD (Aadhaar / PAN)
    // =====================================================
<<<<<<< HEAD
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType,
            @RequestHeader(name = "Authorization", required = false) String token
    ) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("❌ Missing / Invalid Authorization Token");
            }
            String jwt = token.substring(7);
            Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

=======
    @PostMapping( value = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file,@RequestParam("documentType") String documentType,
            @RequestHeader(name = "Authorization", required = false) String token) {
                try {

            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("❌ Missing / Invalid Authorization Token");
            }

            // Extract userId from JWT
            String jwt = token.substring(7);
            Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

            // Validate & parse document type
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
            DocumentType docType;
            try {
                docType = DocumentType.valueOf(documentType.toUpperCase());
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("❌ Invalid documentType! Allowed: AADHAAR, PAN");
            }

<<<<<<< HEAD
            Document response = documentService.uploadDocument(userId, docType, file);
=======
            System.out.println("📌 Upload request received:");
            System.out.println("User ID: " + userId);
            System.out.println("Document: " + docType);
            System.out.println("File: " + file.getOriginalFilename());

            // Call your service (this does OCR + face etc.)
            Document response = documentService.uploadDocument(userId, docType, file);

            System.out.println("📌 OCR + Face Extraction Response: " + response);

>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
<<<<<<< HEAD
            return ResponseEntity.internalServerError().body("❌ Server Error: " + e.getMessage());
=======
            return ResponseEntity.internalServerError()
                    .body("❌ Server Error: " + e.getMessage());
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
        }
    }

    // =====================================================
    // 📌 2️⃣ USER ENTERED DETAILS (Manual form)
    // =====================================================
<<<<<<< HEAD
    @PostMapping("/user-details")
    public ResponseEntity<?> saveUserDetails(@RequestBody UserEnteredDetailsDto dto) {
=======

    @PostMapping("/user-details")
    public ResponseEntity<?> saveUserDetails(@RequestBody UserEnteredDetailsDto dto) {
        // userId is set inside KycDetailsService via SecurityContext
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
        kycDetailsService.saveOrUpdateUserEnteredDetails(dto);
        return ResponseEntity.ok("User details saved successfully");
    }

    @GetMapping("/user-details")
    public ResponseEntity<?> getUserDetails() {
        return kycDetailsService.getUserEnteredDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
<<<<<<< HEAD
    // 📌 3️⃣ GET Aadhaar Extracted Details
    // =====================================================
    @GetMapping("/aadhaar")
    public ResponseEntity<?> getAadhaarDetails(@RequestHeader("Authorization") String token) {
=======
    // 📌 3️⃣ SIMPLE TEST ENDPOINT
    // =====================================================
    @GetMapping("/test")
    public String testAPI() {
        return "Document Upload API is running ✔";
    }

    // =====================================================
// 📌 3️⃣ GET Aadhaar Extracted Details
// =====================================================
    @GetMapping("/aadhaar")
    public ResponseEntity<?> getAadhaarDetails(
            @RequestHeader(name="Authorization") String token
    ) {
        String jwt = token.substring(7);
        Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
        return kycDetailsService.getAadhaarDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

<<<<<<< HEAD
    // =====================================================
    // 📌 4️⃣ GET PAN Extracted Details
    // =====================================================
    @GetMapping("/pan")
    public ResponseEntity<?> getPanDetails(@RequestHeader("Authorization") String token) {
=======

    // =====================================================
// 📌 4️⃣ GET PAN Extracted Details
// =====================================================
    @GetMapping("/pan")
    public ResponseEntity<?> getPanDetails(
            @RequestHeader(name="Authorization") String token
    ) {
        String jwt = token.substring(7);
        Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
        return kycDetailsService.getPanDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

<<<<<<< HEAD
    // =====================================================
    // ⭐ NEW → FACE MATCH API
    // =====================================================
    @GetMapping("/face-match")
    public ResponseEntity<FaceMatchResponse> verifyFace(@RequestHeader("Authorization") String token) {

        // 🔐 Token validation already handled by JWT filter
        FaceMatchResponse result = faceMatchingService.matchFaces();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/match-identity")
    public ResponseEntity<?> matchIdentity(
            @RequestHeader("Authorization") String token
    ) {
        String jwt = token.substring(7);
        Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

        return ResponseEntity.ok(identityService.matchIdentity());
    }

    // ===== TEST API =====
    @GetMapping("/test")
    public String testAPI() {
        return "Document Upload API is running ✔";
    }
=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
}

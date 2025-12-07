package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.IdentityMatchResponse;
import com.kyc.e_kyc.Dto.FaceMatchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class KycMatchingService {

    @Autowired private KycDetailsService kycService;
    @Autowired private FaceMatchingService faceMatchService;

    public IdentityMatchResponse matchIdentity() {

        var userOpt = kycService.getUserEnteredDetails();
        var aadhaarOpt = kycService.getAadhaarDetails();
        var panOpt = kycService.getPanDetails();

        IdentityMatchResponse response = new IdentityMatchResponse();

        if (userOpt.isEmpty()) {
            response.setMessage("❌ User details not entered yet!");
            return response;
        }

        var user = userOpt.get();

        boolean nameMatch = false, dobMatch = false, fatherMatch = false, aadhaarMatch = false, panMatch = false;

        if (aadhaarOpt.isPresent()) {
            var a = aadhaarOpt.get();
            nameMatch |= user.getFullName().equalsIgnoreCase(a.getExtractedName());
            dobMatch |= user.getDob().equalsIgnoreCase(a.getExtractedDob());
            aadhaarMatch = user.getAadhaarNumber() == null ||
                    user.getAadhaarNumber().equalsIgnoreCase(a.getAadhaarNumber());
        }

        if (panOpt.isPresent()) {
            var p = panOpt.get();
            nameMatch |= user.getFullName().equalsIgnoreCase(p.getExtractedName());
            dobMatch &= user.getDob().equalsIgnoreCase(p.getExtractedDob());
            fatherMatch = user.getFatherName() == null ||
                    user.getFatherName().equalsIgnoreCase(p.getExtractedFatherName());
            panMatch = user.getPanNumber() == null ||
                    user.getPanNumber().equalsIgnoreCase(p.getPanNumber());
        }

        // 🧠 Face Matching
        FaceMatchResponse faceResponse = faceMatchService.matchFaces();
        double faceMatchPercentage = faceResponse.getScore();

        boolean faceMatch = faceResponse.isMatched();

        // Set response fields
        response.setNameMatch(nameMatch);
        response.setDobMatch(dobMatch);
        response.setFatherMatch(fatherMatch);
        response.setAadhaarMatch(aadhaarMatch);
        response.setPanMatch(panMatch);
        response.setFaceMatchedPercentage(faceMatchPercentage);
//        response.setFaceMatched(faceMatch);
//        response.setFaceMatchScore(faceResponse.getScore());

        // Final KYC decision
        boolean fullyVerified = nameMatch && dobMatch && aadhaarMatch && panMatch && faceMatch;
        response.setFullyVerified(fullyVerified);

        response.setMessage(
                fullyVerified ?
                        "🎯 Full KYC Match Success" :
                        "⚠ Some fields do not match! Please verify"
        );

        return response;
    }
}

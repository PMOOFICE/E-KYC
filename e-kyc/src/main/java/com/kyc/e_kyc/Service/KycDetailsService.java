package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dao.AadhaarDetailsRepository;
import com.kyc.e_kyc.Dao.PanDetailsRepository;
import com.kyc.e_kyc.Dao.UserEnteredDetailsRepository;
import com.kyc.e_kyc.Dto.AadhaarDetailsDto;
import com.kyc.e_kyc.Dto.PanDetailsDto;
import com.kyc.e_kyc.Dto.UserEnteredDetailsDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class KycDetailsService {

    private final UserEnteredDetailsRepository userEnteredRepo;
    private final AadhaarDetailsRepository aadhaarRepo;
    private final PanDetailsRepository panRepo;

    public KycDetailsService(UserEnteredDetailsRepository userEnteredRepo,
                             AadhaarDetailsRepository aadhaarRepo,
                             PanDetailsRepository panRepo) {
        this.userEnteredRepo = userEnteredRepo;
        this.aadhaarRepo = aadhaarRepo;
        this.panRepo = panRepo;
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // assuming JWT subject = user_id
        return Long.parseLong(auth.getName());
    }

    // ----- USER ENTERED DETAILS -----

    public void saveOrUpdateUserEnteredDetails(UserEnteredDetailsDto dto) {
        Long userId = getCurrentUserId();
        dto.setUserId(userId);
        userEnteredRepo.upsert(dto);
    }

    public Optional<UserEnteredDetailsDto> getUserEnteredDetails() {
        Long userId = getCurrentUserId();
        return userEnteredRepo.findByUserId(userId);
    }

    // ----- AADHAAR EXTRACTED DETAILS -----

    public void saveOrUpdateAadhaarDetails(AadhaarDetailsDto dto) {
        Long userId = getCurrentUserId();
        dto.setUserId(userId);
        aadhaarRepo.upsert(dto);
    }

    public Optional<AadhaarDetailsDto> getAadhaarDetails() {
        Long userId = getCurrentUserId();
        return aadhaarRepo.findByUserId(userId);
    }

    // ----- PAN EXTRACTED DETAILS -----

    public void saveOrUpdatePanDetails(PanDetailsDto dto) {
        Long userId = getCurrentUserId();
        dto.setUserId(userId);
        panRepo.upsert(dto);
    }

    public Optional<PanDetailsDto> getPanDetails() {
        Long userId = getCurrentUserId();
        return panRepo.findByUserId(userId);
    }
}

package com.kyc.e_kyc.Dao;

import com.kyc.e_kyc.Dto.AadhaarDetailsDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AadhaarDetailsRepository {

    private final JdbcTemplate jdbcTemplate;

    public AadhaarDetailsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<AadhaarDetailsDto> mapper = (rs, rowNum) -> {
        AadhaarDetailsDto dto = new AadhaarDetailsDto();
        dto.setId(rs.getLong("id"));
        dto.setUserId(rs.getLong("user_id"));
        dto.setExtractedName(rs.getString("extracted_name"));
        dto.setExtractedDob(rs.getString("extracted_dob"));
        dto.setExtractedGender(rs.getString("extracted_gender"));
        dto.setExtractedFatherName(rs.getString("extracted_father_name"));
        dto.setAadhaarNumber(rs.getString("aadhaar_number"));
        return dto;
    };

    public Optional<AadhaarDetailsDto> findByUserId(Long userId) {
        String sql = "SELECT * FROM aadhaar_details WHERE user_id = ?";
        return jdbcTemplate.query(sql, mapper, userId)
                .stream().findFirst();
    }

    public void upsert(AadhaarDetailsDto dto) {
        String sql = """
            INSERT INTO aadhaar_details
                (user_id, extracted_name, extracted_dob, extracted_gender,
                 extracted_father_name, aadhaar_number)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                extracted_name = VALUES(extracted_name),
                extracted_dob = VALUES(extracted_dob),
                extracted_gender = VALUES(extracted_gender),
                extracted_father_name = VALUES(extracted_father_name),
                aadhaar_number = VALUES(aadhaar_number),
                updated_at = CURRENT_TIMESTAMP
            """;

        jdbcTemplate.update(sql,
                dto.getUserId(),
                dto.getExtractedName(),
                dto.getExtractedDob(),
                dto.getExtractedGender(),
                dto.getExtractedFatherName(),
                dto.getAadhaarNumber()
        );
    }
}

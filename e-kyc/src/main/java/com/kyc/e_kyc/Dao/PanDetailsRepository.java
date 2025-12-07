package com.kyc.e_kyc.Dao;

import com.kyc.e_kyc.Dto.PanDetailsDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PanDetailsRepository {

    private final JdbcTemplate jdbcTemplate;

    public PanDetailsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PanDetailsDto> mapper = (rs, rowNum) -> {
        PanDetailsDto dto = new PanDetailsDto();
        dto.setId(rs.getLong("id"));
        dto.setUserId(rs.getLong("user_id"));
        dto.setExtractedName(rs.getString("extracted_name"));
        dto.setExtractedFatherName(rs.getString("extracted_father_name"));
        dto.setPanNumber(rs.getString("pan_number"));
        dto.setExtractedDob(rs.getString("extracted_dob"));
        dto.setPhotoPath(rs.getString("photo_path"));  // ⬅️ NEW
        return dto;
    };

    public Optional<PanDetailsDto> findByUserId(Long userId) {
        String sql = "SELECT * FROM pan_details WHERE user_id = ?";
        return jdbcTemplate.query(sql, mapper, userId)
                .stream().findFirst();
    }

    public void upsert(PanDetailsDto dto) {
        String sql = """
            INSERT INTO pan_details
                (user_id, extracted_name, extracted_father_name,
                 pan_number, extracted_dob, photo_path)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                extracted_name = VALUES(extracted_name),
                extracted_father_name = VALUES(extracted_father_name),
                pan_number = VALUES(pan_number),
                extracted_dob = VALUES(extracted_dob),
                photo_path = VALUES(photo_path),
                updated_at = CURRENT_TIMESTAMP
            """;

        jdbcTemplate.update(sql,
                dto.getUserId(),
                dto.getExtractedName(),
                dto.getExtractedFatherName(),
                dto.getPanNumber(),
                dto.getExtractedDob(),
                dto.getPhotoPath()
        );
    }
}

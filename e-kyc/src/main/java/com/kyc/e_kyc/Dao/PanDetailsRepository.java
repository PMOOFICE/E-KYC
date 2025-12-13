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
<<<<<<< HEAD
        dto.setPhotoPath(rs.getString("photo_path"));  // ⬅️ NEW
=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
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
<<<<<<< HEAD
                (user_id, extracted_name, extracted_father_name,
                 pan_number, extracted_dob, photo_path)
            VALUES (?, ?, ?, ?, ?, ?)
=======
                (user_id, extracted_name, extracted_father_name, pan_number, extracted_dob)
            VALUES (?, ?, ?, ?, ?)
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
            ON DUPLICATE KEY UPDATE
                extracted_name = VALUES(extracted_name),
                extracted_father_name = VALUES(extracted_father_name),
                pan_number = VALUES(pan_number),
                extracted_dob = VALUES(extracted_dob),
<<<<<<< HEAD
                photo_path = VALUES(photo_path),
=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
                updated_at = CURRENT_TIMESTAMP
            """;

        jdbcTemplate.update(sql,
                dto.getUserId(),
                dto.getExtractedName(),
                dto.getExtractedFatherName(),
                dto.getPanNumber(),
<<<<<<< HEAD
                dto.getExtractedDob(),
                dto.getPhotoPath()
=======
                dto.getExtractedDob()
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
        );
    }
}

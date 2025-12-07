package com.kyc.e_kyc.Dao;

import com.kyc.e_kyc.Dto.UserEnteredDetailsDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserEnteredDetailsRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserEnteredDetailsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<UserEnteredDetailsDto> mapper = (rs, rowNum) -> {
        UserEnteredDetailsDto dto = new UserEnteredDetailsDto();
        dto.setId(rs.getLong("id"));
        dto.setUserId(rs.getLong("user_id"));
        dto.setFullName(rs.getString("full_name"));
        dto.setDob(rs.getString("dob"));
        dto.setGender(rs.getString("gender"));
        dto.setFatherName(rs.getString("father_name"));
        dto.setAadhaarNumber(rs.getString("aadhaar_number"));
        dto.setPanNumber(rs.getString("pan_number"));
        return dto;
    };

    public Optional<UserEnteredDetailsDto> findByUserId(Long userId) {
        String sql = "SELECT * FROM user_entered_details WHERE user_id = ?";
        return jdbcTemplate.query(sql, mapper, userId)
                .stream().findFirst();
    }

    public void upsert(UserEnteredDetailsDto dto) {
        String sql = """
            INSERT INTO user_entered_details
                (user_id, full_name, dob, gender, father_name, aadhaar_number, pan_number)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                full_name = VALUES(full_name),
                dob = VALUES(dob),
                gender = VALUES(gender),
                father_name = VALUES(father_name),
                aadhaar_number = VALUES(aadhaar_number),
                pan_number = VALUES(pan_number),
                updated_at = CURRENT_TIMESTAMP
            """;

        jdbcTemplate.update(sql,
                dto.getUserId(),
                dto.getFullName(),
                dto.getDob(),
                dto.getGender(),
                dto.getFatherName(),
                dto.getAadhaarNumber(),
                dto.getPanNumber()
        );
    }
}

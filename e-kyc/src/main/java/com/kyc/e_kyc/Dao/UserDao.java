package com.kyc.e_kyc.Dao;


import com.kyc.e_kyc.Entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao {

    @Autowired
    private JdbcTemplate jdbc;

    // Find user by email
    public User findByEmail(String email) {
        try {
            return jdbc.queryForObject(
                "SELECT * FROM users WHERE email = ?",
                new Object[]{email},
                (rs, rowNum) -> {
                    User u = new User();
                    u.setUserId(rs.getString("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    return u;
                }
            );
        } catch (Exception e) {
            return null;
        }
    }

    // Find user by username
//    public User findByUsername(String username) {
//        try {
//            return jdbc.queryForObject(
//                    "SELECT * FROM users WHERE username = ?",
//                    new Object[]{username},
//                    (rs, rowNum) -> {
//                        User u = new User();
//                        u.setUserId(rs.getString("user_id"));
//                        u.setEmail(rs.getString("email"));
//                        u.setPassword(rs.getString("password"));
//                        u.setRole(rs.getString("role"));
//                        return u;
//                    }
//            );
//        } catch (Exception e) {
//            return null;
//        }
//    }

    // Insert new user
    public int save(User user) {
        String sql = """
    INSERT INTO users (name, email, password, role)
    VALUES (?, ?, ?, ?)
    """;

        return jdbc.update(sql,
                user.getName(),
                user.getEmail(),
                user.getPassword(),
                user.getRole()
        );
    }
}

package com.kyc.e_kyc.Service;


import com.kyc.e_kyc.Dao.UserDao;
import com.kyc.e_kyc.Dto.UserDto;
import com.kyc.e_kyc.Entity.User;
import com.kyc.e_kyc.config.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public String signup(UserDto userDto) {
        if (userDto == null) {
            log.error("Signup failed: user data is null");
        }
        if (userDto.getEmail() == null || userDto.getEmail().isBlank()) {
            log.error("Signup failed: email is empty");
        }
        if (userDto.getPassword() == null || userDto.getPassword().isBlank()) {
            log.error("Signup failed: password is empty");
        }
        if (userDao.findByEmail(userDto.getEmail()) != null) {
            log.warn("Signup failed: email already registered - {}", userDto.getEmail());
            throw new RuntimeException("Email already registered");
        }
//        if (userDao.findByUsername(userDto.getUsername()) != null) {
//            log.warn("Signup failed: username already taken - {}", userDto.getUsername());
//            throw new RuntimeException("Username already taken");
//        }

        // Create user
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setEmail(userDto.getEmail());
        user.setPassword(BCrypt.hashpw(userDto.getPassword(), BCrypt.gensalt()));
        user.setRole("USER");// by default role is set as user

        // Save to DB
        userDao.save(user);

        log.info("New user registered successfully: {}", user.getEmail());

        return "Signup successful";
    }

    public String login(String identifier, String password) {
        User dbUser = userDao.findByEmail(identifier.toLowerCase());

        if (dbUser == null) {
            throw new RuntimeException("User not found");
        }

        if (!BCrypt.checkpw(password, dbUser.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // ⭐ TOKEN NOW CONTAINS USER ID
        return jwtUtil.generateToken(dbUser.getUserId(), dbUser.getRole());
    }
}
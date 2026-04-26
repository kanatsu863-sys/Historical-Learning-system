package com.example.historicallearning.controller;

import com.example.historicallearning.model.User;
import com.example.historicallearning.service.AuthService;
import com.example.historicallearning.service.CaptchaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/captcha")
    public ResponseEntity<Map<String, Object>> getCaptcha() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, String> captchaData = captchaService.generateCaptcha();
            response.put("success", true);
            response.put("captchaKey", captchaData.get("captchaKey"));
            response.put("captchaImage", captchaData.get("captchaImage"));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("生成验证码失败: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "生成验证码失败");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        logger.info("Login request received: {}", loginData.get("username"));
        String username = loginData.get("username");
        String password = loginData.get("password");
        String userType = loginData.get("userType") != null ? loginData.get("userType") : "user";
        String captchaKey = loginData.get("captchaKey");
        String captchaCode = loginData.get("captchaCode");

        Map<String, Object> response = new HashMap<>();

        if (!captchaService.verify(captchaKey, captchaCode)) {
            response.put("success", false);
            response.put("message", "验证码错误或已失效");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        try {
            User user = authService.login(username, password, userType);

            if (user != null) {
                logger.info("User found: {}", username);
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("username", user.getUsername());
                userInfo.put("email", user.getEmail());
                userInfo.put("nickname", user.getNickname());
                userInfo.put("avatar", user.getAvatar());
                userInfo.put("bio", user.getBio());
                userInfo.put("roles", new ArrayList<String>());

                response.put("success", true);
                response.put("message", "登录成功");
                response.put("user", userInfo);
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                logger.info("Invalid username or password: {}", username);
                response.put("success", false);
                response.put("message", "用户名或密码错误");
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
        } catch (RuntimeException e) {
            logger.error("Login error: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Login error: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "服务器错误");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        try {
            User registeredUser = authService.register(user);

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", registeredUser.getId());
            userInfo.put("username", registeredUser.getUsername());
            userInfo.put("email", registeredUser.getEmail());
            userInfo.put("nickname", registeredUser.getNickname());
            userInfo.put("avatar", registeredUser.getAvatar());
            userInfo.put("bio", registeredUser.getBio());
            userInfo.put("roles", new ArrayList<String>());

            response.put("success", true);
            response.put("message", "注册成功");
            response.put("user", userInfo);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
}

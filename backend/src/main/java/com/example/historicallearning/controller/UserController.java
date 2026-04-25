package com.example.historicallearning.controller;

import com.example.historicallearning.model.User;
import com.example.historicallearning.service.UserService;
import com.example.historicallearning.service.StudyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private StudyRecordService studyRecordService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User createdUser = userService.registerUser(user);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody Map<String, Object> userMap) {
        Optional<User> existingUserOpt = userService.getUserById(id);
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            // 只更新非空的字段
            if (userMap.containsKey("username") && userMap.get("username") != null) {
                existingUser.setUsername((String) userMap.get("username"));
            }
            if (userMap.containsKey("email") && userMap.get("email") != null) {
                existingUser.setEmail((String) userMap.get("email"));
            }
            if (userMap.containsKey("bio") && userMap.get("bio") != null) {
                existingUser.setBio((String) userMap.get("bio"));
            }
            if (userMap.containsKey("nickname") && userMap.get("nickname") != null) {
                existingUser.setNickname((String) userMap.get("nickname"));
            }
            if (userMap.containsKey("avatar") && userMap.get("avatar") != null) {
                existingUser.setAvatar((String) userMap.get("avatar"));
            }
            // 密码字段不在这里更新，应该有专门的修改密码接口
            
            User updatedUser = userService.updateUser(existingUser);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            userService.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 学习统计
    @GetMapping("/{id}/study-stats")
    public ResponseEntity<Map<String, Object>> getStudyStats(@PathVariable("id") Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            Map<String, Object> stats = studyRecordService.getStudyStatsByUserId(id);
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 头像上传
    @PostMapping("/avatar/upload")
    public ResponseEntity<Map<String, Object>> uploadAvatar(@RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            return new ResponseEntity<>(Map.of("success", false, "message", "文件不能为空"), HttpStatus.BAD_REQUEST);
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (!contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
            return new ResponseEntity<>(Map.of("success", false, "message", "只支持JPG和PNG格式的图片"), HttpStatus.BAD_REQUEST);
        }

        // 检查文件大小（2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            return new ResponseEntity<>(Map.of("success", false, "message", "图片大小不能超过2MB"), HttpStatus.BAD_REQUEST);
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + fileExtension;

        // 上传目录 - 使用固定路径
        String uploadDir = "F:\\program123\\uploads\\avatars";
        File dir = new File(uploadDir);
        System.out.println("Upload directory: " + dir.getAbsolutePath());
        System.out.println("Directory exists: " + dir.exists());
        if (!dir.exists()) {
            System.out.println("Creating directory...");
            boolean created = dir.mkdirs();
            System.out.println("Directory created: " + created);
        }

        // 保存文件
        try {
            File dest = new File(dir, fileName);
            System.out.println("Saving file to: " + dest.getAbsolutePath());
            file.transferTo(dest);
            System.out.println("File saved successfully");

            // 生成访问URL - 使用相对路径
            String avatarUrl = "/uploads/avatars/" + fileName;

            // 更新用户头像URL
            Optional<User> userOpt = userService.getUserById(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setAvatar(avatarUrl);
                userService.updateUser(user);
                System.out.println("User avatar updated successfully");
            }

            return new ResponseEntity<>(Map.of("success", true, "data", avatarUrl), HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>(Map.of("success", false, "message", "文件上传失败: " + e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 修改密码
    @PostMapping("/{id}/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@PathVariable("id") Long id, @RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        if (oldPassword == null || newPassword == null || oldPassword.isEmpty() || newPassword.isEmpty()) {
            return new ResponseEntity<>(Map.of("success", false, "message", "原密码和新密码不能为空"), HttpStatus.BAD_REQUEST);
        }
        
        boolean success = userService.changePassword(id, oldPassword, newPassword);
        
        if (success) {
            return new ResponseEntity<>(Map.of("success", true, "message", "密码修改成功"), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(Map.of("success", false, "message", "原密码错误或用户不存在"), HttpStatus.BAD_REQUEST);
        }
    }
}

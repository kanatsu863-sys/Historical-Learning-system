package com.example.historicallearning.controller;

import com.example.historicallearning.model.User;
import com.example.historicallearning.service.UserService;
import com.example.historicallearning.service.StudyRecordService;
import com.example.historicallearning.service.FollowService;
import com.example.historicallearning.service.FavoriteService;
import com.example.historicallearning.dao.PostRepository;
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

    @Autowired
    private FollowService followService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private PostRepository postRepository;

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

    @GetMapping("/{id}/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(
            @PathVariable("id") Long id,
            @RequestParam(required = false) Long viewerId) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        User user = userOpt.get();
        boolean isSelf = viewerId != null && viewerId.equals(id);
        boolean isPrivate = Boolean.TRUE.equals(user.getPrivateAccount());

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("nickname", user.getNickname());
        profile.put("avatar", user.getAvatar());
        profile.put("bio", user.getBio());
        profile.put("isSelf", isSelf);
        profile.put("isPrivate", isPrivate);
        profile.put("followingCount", followService.getFollowingCount(id));
        profile.put("followerCount", followService.getFollowerCount(id));

        if (viewerId != null) {
            profile.put("isFollowing", followService.isFollowing(viewerId, id));
        } else {
            profile.put("isFollowing", false);
        }

        if (isSelf || !isPrivate) {
            profile.put("studyDays", user.getStudyDays());
            profile.put("completedQuestions", user.getCompletedQuestions());
            int correct = user.getCorrectQuestions() != null ? user.getCorrectQuestions() : 0;
            int completed = user.getCompletedQuestions() != null ? user.getCompletedQuestions() : 0;
            profile.put("correctRate", completed > 0 ? Math.round((double) correct / completed * 100) : 0);
            profile.put("postCount", postRepository.findByUser_Id(id).size());
        }

        if (isSelf) {
            profile.put("email", user.getEmail());
        }

        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @GetMapping("/{id}/posts")
    public ResponseEntity<List<Map<String, Object>>> getUserPosts(@PathVariable("id") Long id) {
        List<com.example.historicallearning.model.Post> posts = postRepository.findByUser_Id(id);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (com.example.historicallearning.model.Post post : posts) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", post.getId());
            map.put("title", post.getTitle());
            map.put("category", post.getCategory());
            map.put("likeCount", post.getLikeCount());
            map.put("commentCount", post.getCommentCount());
            map.put("viewCount", post.getViewCount());
            map.put("createTime", post.getCreateTime());
            result.add(map);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/{id}/favorites")
    public ResponseEntity<Map<String, Object>> getUserFavoritesProfile(
            @PathVariable("id") Long id,
            @RequestParam(required = false) Long viewerId) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        User user = userOpt.get();
        boolean isSelf = viewerId != null && viewerId.equals(id);
        boolean isPrivate = Boolean.TRUE.equals(user.getPrivateAccount());

        if (!isSelf && isPrivate) {
            Map<String, Object> result = new HashMap<>();
            result.put("private", true);
            return new ResponseEntity<>(result, HttpStatus.OK);
        }
        return new ResponseEntity<>(favoriteService.getUserFavoritesWithDetails(id), HttpStatus.OK);
    }

    @PutMapping("/{id}/privacy")
    public ResponseEntity<Map<String, Object>> updatePrivacy(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Boolean> body) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        User user = userOpt.get();
        user.setPrivateAccount(body.getOrDefault("privateAccount", false));
        userService.updateUser(user);
        return new ResponseEntity<>(Map.of("success", true, "privateAccount", user.getPrivateAccount()), HttpStatus.OK);
    }
}

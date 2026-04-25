package com.example.historicallearning.service;

import com.example.historicallearning.dao.RoleRepository;
import com.example.historicallearning.dao.UserRepository;
import com.example.historicallearning.model.Role;
import com.example.historicallearning.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User login(String username, String password, String userType) {
        User user = userRepository.findByUsername(username);
        if (user != null) {
            boolean passwordMatch = false;
            String storedPassword = user.getPassword();
            
            if (storedPassword != null && storedPassword.startsWith("$2a$")) {
                passwordMatch = passwordEncoder.matches(password, storedPassword);
            } else {
                passwordMatch = password.equals(storedPassword);
            }
            
            if (passwordMatch) {
                if ("admin".equals(userType)) {
                    Set<Role> roles = user.getRoles();
                    boolean isAdmin = false;
                    if (roles != null) {
                        for (Role role : roles) {
                            if ("admin".equals(role.getName())) {
                                isAdmin = true;
                                break;
                            }
                        }
                    }
                    if (!isAdmin) {
                        throw new RuntimeException("您不是管理员!请选择普通用户登录");
                    }
                }
                
                user.setRoles(null);
                user.setWrongQuestions(null);
                user.setPosts(null);
                user.setComments(null);
                user.setLikes(null);
                return user;
            }
        }
        return null;
    }

    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        user.setRoles(null);
        user.setWrongQuestions(null);
        user.setPosts(null);
        user.setComments(null);
        user.setLikes(null);
        
        User savedUser = userRepository.save(user);
        return savedUser;
    }
}

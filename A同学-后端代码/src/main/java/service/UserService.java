package com.repair.service;

import com.repair.dto.LoginDto;
import com.repair.dto.RegisterDto;
import com.repair.entity.User;
import com.repair.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务
 * 处理用户注册、登录、信息管理
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 用户登录验证
     *
     * @param loginDto 登录信息
     * @return 包含用户信息的 Map
     * @throws IllegalArgumentException 用户名或密码错误
     */
    public Map<String, Object> login(LoginDto loginDto) {
        User user = userRepository.findByUsername(loginDto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (!user.getEnabled()) {
            throw new IllegalArgumentException("账号已被禁用");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        result.put("role", user.getRole().name());
        result.put("phone", user.getPhone());
        return result;
    }

    /**
     * 用户注册（默认学生角色）
     */
    public User register(RegisterDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setRole(User.Role.STUDENT);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    /**
     * 获取所有用户列表（管理员）
     */
    public List<User> listAll() {
        return userRepository.findAll();
    }

    /**
     * 获取所有维修员列表
     */
    public List<User> listRepairers() {
        return userRepository.findByRole(User.Role.REPAIRER);
    }

    /**
     * 更新用户信息（管理员）
     */
    public User updateUser(Long id, User updateData) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (updateData.getName() != null) {
            user.setName(updateData.getName());
        }
        if (updateData.getPhone() != null) {
            user.setPhone(updateData.getPhone());
        }
        if (updateData.getRole() != null) {
            user.setRole(updateData.getRole());
        }
        if (updateData.getEnabled() != null) {
            user.setEnabled(updateData.getEnabled());
        }
        return userRepository.save(user);
    }
}

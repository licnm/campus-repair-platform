package com.repair.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 使用继承体系：所有角色的基础用户信息
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String name;

    private String phone;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Boolean enabled = true;

    private LocalDateTime createdAt;

    /**
     * 用户角色枚举
     */
    public enum Role {
        STUDENT,   // 学生
        REPAIRER,  // 维修员
        ADMIN      // 管理员
    }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        if (enabled == null) {
            enabled = true;
        }
    }
}

package com.repair.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 报修单实体类
 * 核心业务实体，记录了报修的完整生命周期
 */
@Entity
@Table(name = "repair_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String location;

    private String imageUrl;

    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "repairer_id")
    private User repairer;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 报修单状态枚举
     * PENDING_ASSIGN  → 待分配
     * PENDING_ACCEPT  → 待接单
     * REPAIRING       → 维修中
     * PENDING_RATE    → 待评价
     * COMPLETED       → 已完成
     * CANCELLED       → 已取消
     */
    public enum Status {
        PENDING_ASSIGN,
        PENDING_ACCEPT,
        REPAIRING,
        PENDING_RATE,
        COMPLETED,
        CANCELLED
    }

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (status == null) {
            status = Status.PENDING_ASSIGN;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

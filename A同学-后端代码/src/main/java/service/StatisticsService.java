package com.repair.service;

import com.repair.entity.RepairOrder;
import com.repair.entity.User;
import com.repair.repository.RepairOrderRepository;
import com.repair.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 统计服务
 * 为管理员看板提供数据统计
 */
@Service
public class StatisticsService {

    private final RepairOrderRepository repairOrderRepository;
    private final UserRepository userRepository;

    public StatisticsService(RepairOrderRepository repairOrderRepository,
                             UserRepository userRepository) {
        this.repairOrderRepository = repairOrderRepository;
        this.userRepository = userRepository;
    }

    /**
     * 获取仪表盘概览数据
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalOrders", repairOrderRepository.count());
        stats.put("pendingOrders", repairOrderRepository.countByStatus(RepairOrder.Status.PENDING_ASSIGN)
                + repairOrderRepository.countByStatus(RepairOrder.Status.PENDING_ACCEPT));
        stats.put("repairingOrders", repairOrderRepository.countByStatus(RepairOrder.Status.REPAIRING));
        stats.put("completedOrders", repairOrderRepository.countByStatus(RepairOrder.Status.COMPLETED));
        return stats;
    }

    /**
     * 获取报修单状态分布（用于饼图）
     */
    public List<Map<String, Object>> getOrderStatusDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();
        for (RepairOrder.Status status : RepairOrder.Status.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", getStatusName(status));
            item.put("value", repairOrderRepository.countByStatus(status));
            distribution.add(item);
        }
        return distribution;
    }

    /**
     * 获取维修员工作量统计（用于柱状图）
     */
    public List<Map<String, Object>> getRepairerStats() {
        List<User> repairers = userRepository.findByRole(User.Role.REPAIRER);
        List<Map<String, Object>> stats = new ArrayList<>();
        for (User repairer : repairers) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", repairer.getName());
            item.put("value", repairOrderRepository.countByRepairerAndStatus(repairer, RepairOrder.Status.COMPLETED));
            stats.add(item);
        }
        return stats;
    }

    private String getStatusName(RepairOrder.Status status) {
        switch (status) {
            case PENDING_ASSIGN: return "待分配";
            case PENDING_ACCEPT: return "待接单";
            case REPAIRING: return "维修中";
            case PENDING_RATE: return "待评价";
            case COMPLETED: return "已完成";
            case CANCELLED: return "已取消";
            default: return status.name();
        }
    }
}

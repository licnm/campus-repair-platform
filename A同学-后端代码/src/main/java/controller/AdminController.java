package com.repair.controller;

import com.repair.common.Result;
import com.repair.dto.AssignDto;
import com.repair.entity.RepairOrder;
import com.repair.entity.User;
import com.repair.service.RepairOrderService;
import com.repair.service.StatisticsService;
import com.repair.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 * 处理管理员专用的管理操作
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final RepairOrderService repairOrderService;
    private final StatisticsService statisticsService;

    public AdminController(UserService userService,
                           RepairOrderService repairOrderService,
                           StatisticsService statisticsService) {
        this.userService = userService;
        this.repairOrderService = repairOrderService;
        this.statisticsService = statisticsService;
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        return Result.success(userService.listAll());
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/users/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return Result.success("更新成功", userService.updateUser(id, user));
    }

    /**
     * 获取所有报修单
     */
    @GetMapping("/orders")
    public Result<List<RepairOrder>> getAllOrders() {
        return Result.success(repairOrderService.listAllOrders());
    }

    /**
     * 分配维修员
     */
    @PutMapping("/orders/{id}/assign")
    public Result<RepairOrder> assignOrder(@PathVariable Long id,
                                           @RequestBody AssignDto dto,
                                           @org.springframework.security.core.annotation.AuthenticationPrincipal User admin) {
        RepairOrder order = repairOrderService.assignOrder(id, dto.getRepairerId(), admin);
        return Result.success("分配成功", order);
    }

    /**
     * 获取维修员列表
     */
    @GetMapping("/repairers")
    public Result<List<User>> getRepairers() {
        return Result.success(userService.listRepairers());
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("dashboard", statisticsService.getDashboardStats());
        result.put("statusDistribution", statisticsService.getOrderStatusDistribution());
        result.put("repairerStats", statisticsService.getRepairerStats());
        return Result.success(result);
    }
}

package com.repair.controller;

import com.repair.common.Result;
import com.repair.dto.RatingDto;
import com.repair.dto.RepairOrderDto;
import com.repair.dto.UpdateStatusDto;
import com.repair.entity.*;
import com.repair.service.RepairOrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修单控制器
 * 处理报修单的 CRUD 和状态流转
 */
@RestController
@RequestMapping("/api/repair-orders")
public class RepairOrderController {

    private final RepairOrderService repairOrderService;

    public RepairOrderController(RepairOrderService repairOrderService) {
        this.repairOrderService = repairOrderService;
    }

    /**
     * 学生创建报修单
     */
    @PostMapping
    public Result<RepairOrder> createOrder(@Valid @RequestBody RepairOrderDto dto,
                                           @AuthenticationPrincipal User user) {
        RepairOrder order = repairOrderService.createOrder(dto, user);
        return Result.success("报修申请已提交", order);
    }

    /**
     * 学生查看我的报修单
     */
    @GetMapping("/my")
    public Result<List<RepairOrder>> getMyOrders(@AuthenticationPrincipal User user) {
        List<RepairOrder> orders = repairOrderService.listStudentOrders(user.getId());
        return Result.success(orders);
    }

    /**
     * 查看报修单详情（含日志）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        RepairOrder order = repairOrderService.getOrderDetail(id);
        List<RepairLog> logs = repairOrderService.getOrderLogs(id);
        Rating rating = repairOrderService.getOrderRating(id);

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("logs", logs);
        result.put("rating", rating);
        return Result.success(result);
    }

    /**
     * 学生取消报修
     */
    @PutMapping("/{id}/cancel")
    public Result<RepairOrder> cancelOrder(@PathVariable Long id,
                                           @AuthenticationPrincipal User user) {
        RepairOrder order = repairOrderService.cancelOrder(id, user);
        return Result.success("报修已取消", order);
    }

    /**
     * 学生评价
     */
    @PostMapping("/{id}/rate")
    public Result<RepairOrder> rateOrder(@PathVariable Long id,
                                         @Valid @RequestBody RatingDto dto,
                                         @AuthenticationPrincipal User user) {
        RepairOrder order = repairOrderService.rateOrder(id, user, dto);
        return Result.success("评价成功", order);
    }

    /**
     * 维修员查看分配给我的任务
     */
    @GetMapping("/tasks")
    public Result<List<RepairOrder>> getTasks(@AuthenticationPrincipal User user) {
        List<RepairOrder> orders = repairOrderService.listRepairerOrders(user.getId());
        return Result.success(orders);
    }

    /**
     * 维修员接单
     */
    @PutMapping("/{id}/accept")
    public Result<RepairOrder> acceptOrder(@PathVariable Long id,
                                           @AuthenticationPrincipal User user) {
        RepairOrder order = repairOrderService.acceptOrder(id, user);
        return Result.success("已接单", order);
    }

    /**
     * 维修员完成维修
     */
    @PutMapping("/{id}/complete")
    public Result<RepairOrder> completeOrder(@PathVariable Long id,
                                             @RequestBody(required = false) UpdateStatusDto dto,
                                             @AuthenticationPrincipal User user) {
        String content = dto != null ? dto.getContent() : null;
        RepairOrder order = repairOrderService.completeOrder(id, user, content);
        return Result.success("维修完成", order);
    }
}

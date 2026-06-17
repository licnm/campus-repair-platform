package com.repair.service;

import com.repair.dto.RatingDto;
import com.repair.dto.RepairOrderDto;
import com.repair.entity.*;
import com.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 报修单服务（核心业务逻辑）
 * 管理报修单的完整生命周期，包含状态机流转
 */
@Service
public class RepairOrderService {

    private final RepairOrderRepository repairOrderRepository;
    private final RepairLogRepository repairLogRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public RepairOrderService(RepairOrderRepository repairOrderRepository,
                              RepairLogRepository repairLogRepository,
                              RatingRepository ratingRepository,
                              UserRepository userRepository) {
        this.repairOrderRepository = repairOrderRepository;
        this.repairLogRepository = repairLogRepository;
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
    }

    /**
     * 学生创建报修单
     */
    @Transactional
    public RepairOrder createOrder(RepairOrderDto dto, User student) {
        RepairOrder order = new RepairOrder();
        order.setTitle(dto.getTitle());
        order.setDescription(dto.getDescription());
        order.setLocation(dto.getLocation());
        order.setImageUrl(dto.getImageUrl());
        order.setStudent(student);
        order.setStatus(RepairOrder.Status.PENDING_ASSIGN);
        order = repairOrderRepository.save(order);

        addLog(order, "学生提交报修申请", student);
        return order;
    }

    /**
     * 查询学生的报修单列表
     */
    public List<RepairOrder> listStudentOrders(Long studentId) {
        return repairOrderRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    /**
     * 查询维修员的任务列表
     */
    public List<RepairOrder> listRepairerOrders(Long repairerId) {
        return repairOrderRepository.findByRepairerIdOrderByCreatedAtDesc(repairerId);
    }

    /**
     * 查询所有报修单（管理员）
     */
    public List<RepairOrder> listAllOrders() {
        return repairOrderRepository.findAll();
    }

    /**
     * 查询报修单详情
     */
    public RepairOrder getOrderDetail(Long orderId) {
        return repairOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("报修单不存在"));
    }

    /**
     * 管理员分配维修员
     * 状态转换: PENDING_ASSIGN → PENDING_ACCEPT
     */
    @Transactional
    public RepairOrder assignOrder(Long orderId, Long repairerId, User admin) {
        RepairOrder order = getOrderDetail(orderId);
        if (order.getStatus() != RepairOrder.Status.PENDING_ASSIGN) {
            throw new IllegalArgumentException("只能分配待分配状态的报修单");
        }

        User repairer = userRepository.findById(repairerId)
                .orElseThrow(() -> new IllegalArgumentException("维修员不存在"));
        if (repairer.getRole() != User.Role.REPAIRER) {
            throw new IllegalArgumentException("目标用户不是维修员");
        }

        order.setRepairer(repairer);
        order.setStatus(RepairOrder.Status.PENDING_ACCEPT);
        order = repairOrderRepository.save(order);

        addLog(order, "管理员将报修单分配给维修员：" + repairer.getName(), admin);
        return order;
    }

    /**
     * 维修员接单
     * 状态转换: PENDING_ACCEPT → REPAIRING
     */
    @Transactional
    public RepairOrder acceptOrder(Long orderId, User repairer) {
        RepairOrder order = getOrderDetail(orderId);
        if (order.getStatus() != RepairOrder.Status.PENDING_ACCEPT) {
            throw new IllegalArgumentException("只能接取待接单状态的报修单");
        }
        if (!order.getRepairer().getId().equals(repairer.getId())) {
            throw new IllegalArgumentException("该报修单未分配给您");
        }

        order.setStatus(RepairOrder.Status.REPAIRING);
        order = repairOrderRepository.save(order);

        addLog(order, "维修员已接单，开始维修", repairer);
        return order;
    }

    /**
     * 维修员完成维修
     * 状态转换: REPAIRING → PENDING_RATE
     */
    @Transactional
    public RepairOrder completeOrder(Long orderId, User repairer, String content) {
        RepairOrder order = getOrderDetail(orderId);
        if (order.getStatus() != RepairOrder.Status.REPAIRING) {
            throw new IllegalArgumentException("只能完成维修中状态的报修单");
        }
        if (!order.getRepairer().getId().equals(repairer.getId())) {
            throw new IllegalArgumentException("该报修单未分配给您");
        }

        order.setStatus(RepairOrder.Status.PENDING_RATE);
        order = repairOrderRepository.save(order);

        String logContent = "维修员完成维修";
        if (content != null && !content.isEmpty()) {
            logContent += "：" + content;
        }
        addLog(order, logContent, repairer);
        return order;
    }

    /**
     * 学生评价
     * 状态转换: PENDING_RATE → COMPLETED
     */
    @Transactional
    public RepairOrder rateOrder(Long orderId, User student, RatingDto dto) {
        RepairOrder order = getOrderDetail(orderId);
        if (order.getStatus() != RepairOrder.Status.PENDING_RATE) {
            throw new IllegalArgumentException("只能评价待评价状态的报修单");
        }
        if (!order.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("只能评价自己的报修单");
        }

        Rating rating = new Rating();
        rating.setRepairOrder(order);
        rating.setScore(dto.getScore());
        rating.setComment(dto.getComment());
        ratingRepository.save(rating);

        order.setStatus(RepairOrder.Status.COMPLETED);
        order = repairOrderRepository.save(order);

        addLog(order, "学生评价：" + dto.getScore() + "分" +
                (dto.getComment() != null ? " - " + dto.getComment() : ""), student);
        return order;
    }

    /**
     * 学生取消报修
     * 状态转换: PENDING_ASSIGN / PENDING_ACCEPT → CANCELLED
     */
    @Transactional
    public RepairOrder cancelOrder(Long orderId, User student) {
        RepairOrder order = getOrderDetail(orderId);
        if (order.getStatus() != RepairOrder.Status.PENDING_ASSIGN
                && order.getStatus() != RepairOrder.Status.PENDING_ACCEPT) {
            throw new IllegalArgumentException("只能在维修开始前取消报修");
        }
        if (!order.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("只能取消自己的报修单");
        }

        order.setStatus(RepairOrder.Status.CANCELLED);
        order = repairOrderRepository.save(order);

        addLog(order, "学生取消了报修", student);
        return order;
    }

    /**
     * 获取报修单的维修日志列表
     */
    public List<RepairLog> getOrderLogs(Long orderId) {
        return repairLogRepository.findByRepairOrderIdOrderByCreatedAtAsc(orderId);
    }

    /**
     * 获取报修单的评价
     */
    public Rating getOrderRating(Long orderId) {
        return ratingRepository.findByRepairOrderId(orderId).orElse(null);
    }

    /**
     * 添加维修日志
     */
    private void addLog(RepairOrder order, String content, User operator) {
        RepairLog log = new RepairLog();
        log.setRepairOrder(order);
        log.setContent(content);
        log.setOperator(operator);
        repairLogRepository.save(log);
    }
}

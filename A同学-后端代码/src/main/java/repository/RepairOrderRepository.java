package com.repair.repository;

import com.repair.entity.RepairOrder;
import com.repair.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 报修单数据访问层
 */
@Repository
public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {

    /**
     * 按学生ID查询，按创建时间倒序
     */
    List<RepairOrder> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    /**
     * 按维修员ID查询，按创建时间倒序
     */
    List<RepairOrder> findByRepairerIdOrderByCreatedAtDesc(Long repairerId);

    /**
     * 按状态查询
     */
    List<RepairOrder> findByStatusOrderByCreatedAtDesc(RepairOrder.Status status);

    /**
     * 按多个状态查询
     */
    List<RepairOrder> findByStatusInOrderByCreatedAtDesc(List<RepairOrder.Status> statuses);

    /**
     * 统计某状态的数量
     */
    long countByStatus(RepairOrder.Status status);

    /**
     * 统计每个维修员完成的报修单数量
     */
    long countByRepairerAndStatus(User repairer, RepairOrder.Status status);

    /**
     * 按学生ID和状态查询
     */
    List<RepairOrder> findByStudentIdAndStatusOrderByCreatedAtDesc(Long studentId, RepairOrder.Status status);
}

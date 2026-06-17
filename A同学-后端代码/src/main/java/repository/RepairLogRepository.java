package com.repair.repository;

import com.repair.entity.RepairLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 维修日志数据访问层
 */
@Repository
public interface RepairLogRepository extends JpaRepository<RepairLog, Long> {

    /**
     * 按报修单ID查询所有日志，按创建时间升序
     */
    List<RepairLog> findByRepairOrderIdOrderByCreatedAtAsc(Long orderId);
}

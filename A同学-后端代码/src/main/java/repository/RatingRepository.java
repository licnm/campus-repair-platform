package com.repair.repository;

import com.repair.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 评价数据访问层
 */
@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    /**
     * 按报修单ID查询评价
     */
    Optional<Rating> findByRepairOrderId(Long orderId);
}

package com.traffic.repository;

import com.traffic.entity.SignalPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SignalPlanRepository extends JpaRepository<SignalPlan, Long> {
    List<SignalPlan> findTop4ByIntersectionIdOrderByCreatedAtDescIdDesc(Long intersectionId);
}

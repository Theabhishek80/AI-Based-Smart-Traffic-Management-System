package com.traffic.repository;

import com.traffic.entity.TrafficObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrafficObservationRepository extends JpaRepository<TrafficObservation, Long> {
    List<TrafficObservation> findTop20ByIntersectionIdOrderByObservedAtDescIdDesc(Long intersectionId);

    Optional<TrafficObservation> findFirstByIntersectionIdAndDirectionOrderByObservedAtDescIdDesc(
            Long intersectionId, String direction);
}

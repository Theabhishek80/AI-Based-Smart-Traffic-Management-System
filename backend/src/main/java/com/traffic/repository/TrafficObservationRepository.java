package com.traffic.repository;
import com.traffic.entity.TrafficObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TrafficObservationRepository extends JpaRepository<TrafficObservation,Long> {
    List<TrafficObservation> findTop20ByIntersectionIdOrderByObservedAtDesc(Long intersectionId);
    List<TrafficObservation> findTop4ByIntersectionIdOrderByObservedAtDesc(Long intersectionId);
}

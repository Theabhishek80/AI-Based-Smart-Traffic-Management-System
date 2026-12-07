package com.traffic.repository;
import com.traffic.entity.Intersection;
import org.springframework.data.jpa.repository.JpaRepository;
public interface IntersectionRepository extends JpaRepository<Intersection,Long> {}

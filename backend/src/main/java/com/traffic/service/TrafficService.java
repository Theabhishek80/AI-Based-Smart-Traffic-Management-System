package com.traffic.service;

import com.traffic.dto.ObservationRequest;
import com.traffic.dto.SignalPlanResponse;
import com.traffic.entity.SignalPlan;
import com.traffic.entity.TrafficObservation;
import com.traffic.repository.IntersectionRepository;
import com.traffic.repository.SignalPlanRepository;
import com.traffic.repository.TrafficObservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class TrafficService {

    private static final List<String> DIRECTIONS = List.of("NORTH", "SOUTH", "EAST", "WEST");
    private static final Set<String> ALLOWED_DIRECTIONS = Set.copyOf(DIRECTIONS);

    private final IntersectionRepository intersections;
    private final TrafficObservationRepository observations;
    private final SignalPlanRepository plans;

    public TrafficService(
            IntersectionRepository intersections,
            TrafficObservationRepository observations,
            SignalPlanRepository plans) {
        this.intersections = intersections;
        this.observations = observations;
        this.plans = plans;
    }

    @Transactional
    public TrafficObservation saveObservation(ObservationRequest request) {
        if (!intersections.existsById(request.intersectionId())) {
            throw new NoSuchElementException("Intersection not found: " + request.intersectionId());
        }

        String direction = request.direction().trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_DIRECTIONS.contains(direction)) {
            throw new IllegalArgumentException("Direction must be NORTH, SOUTH, EAST or WEST.");
        }

        return observations.save(new TrafficObservation(
                request.intersectionId(),
                direction,
                request.vehicleCount(),
                request.cars(),
                request.motorcycles(),
                request.buses(),
                request.trucks(),
                density(request.vehicleCount())
        ));
    }

    @Transactional
    public List<SignalPlanResponse> calculatePlan(Long intersectionId) {
        if (!intersections.existsById(intersectionId)) {
            throw new NoSuchElementException("Intersection not found: " + intersectionId);
        }

        // Fetch the newest observation independently for each direction.
        // This avoids accidentally selecting multiple historical observations
        // from the same direction when calculating a four-way junction plan.
        List<TrafficObservation> latest = new ArrayList<>();
        for (String direction : DIRECTIONS) {
            observations.findFirstByIntersectionIdAndDirectionOrderByObservedAtDescIdDesc(
                    intersectionId, direction).ifPresent(latest::add);
        }

        int total = latest.stream().mapToInt(TrafficObservation::getVehicleCount).sum();
        List<SignalPlanResponse> result = new ArrayList<>();

        for (String direction : DIRECTIONS) {
            TrafficObservation observation = latest.stream()
                    .filter(item -> item.getDirection().equals(direction))
                    .findFirst()
                    .orElse(null);

            int count = observation == null ? 0 : observation.getVehicleCount();

            // Educational proportional allocation, bounded to 15-60 seconds.
            int greenSeconds = total == 0
                    ? 20
                    : Math.max(15, Math.min(60,
                        (int) Math.round(15 + 45.0 * count / total)));

            String trafficDensity = density(count);
            plans.save(new SignalPlan(
                    intersectionId, direction, greenSeconds, count, trafficDensity));

            result.add(new SignalPlanResponse(
                    direction, count, trafficDensity, greenSeconds));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<TrafficObservation> history(Long intersectionId) {
        if (!intersections.existsById(intersectionId)) {
            throw new NoSuchElementException("Intersection not found: " + intersectionId);
        }
        return observations.findTop20ByIntersectionIdOrderByObservedAtDescIdDesc(intersectionId);
    }

    @Transactional(readOnly = true)
    public List<SignalPlan> latestPlan(Long intersectionId) {
        if (!intersections.existsById(intersectionId)) {
            throw new NoSuchElementException("Intersection not found: " + intersectionId);
        }
        return plans.findTop4ByIntersectionIdOrderByCreatedAtDescIdDesc(intersectionId);
    }

    public static String density(int count) {
        if (count >= 25) return "HIGH";
        if (count >= 10) return "MEDIUM";
        return "LOW";
    }
}

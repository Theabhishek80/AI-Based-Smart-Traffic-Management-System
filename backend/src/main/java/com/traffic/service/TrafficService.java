package com.traffic.service;
import com.traffic.dto.*;
import com.traffic.entity.*;
import com.traffic.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrafficService {
    private final IntersectionRepository intersections;
    private final TrafficObservationRepository observations;
    private final SignalPlanRepository plans;
    public TrafficService(IntersectionRepository i, TrafficObservationRepository o, SignalPlanRepository p) {
        this.intersections=i; this.observations=o; this.plans=p;
    }
    public TrafficObservation saveObservation(ObservationRequest r) {
        if (!intersections.existsById(r.intersectionId())) throw new NoSuchElementException("Intersection not found");
        String density = density(r.vehicleCount());
        return observations.save(new TrafficObservation(r.intersectionId(),r.direction().toUpperCase(),
            r.vehicleCount(),r.cars(),r.motorcycles(),r.buses(),r.trucks(),density));
    }
    public List<SignalPlanResponse> calculatePlan(Long intersectionId) {
        if (!intersections.existsById(intersectionId)) throw new NoSuchElementException("Intersection not found");
        List<TrafficObservation> latest = observations.findTop4ByIntersectionIdOrderByObservedAtDesc(intersectionId);
        Map<String,TrafficObservation> byDirection = latest.stream().collect(Collectors.toMap(
            TrafficObservation::getDirection, x->x, (a,b)->a));
        List<String> dirs=List.of("NORTH","SOUTH","EAST","WEST");
        int total=dirs.stream().mapToInt(d -> byDirection.containsKey(d)?byDirection.get(d).getVehicleCount():0).sum();
        List<SignalPlanResponse> result=new ArrayList<>();
        for(String d:dirs) {
            TrafficObservation o=byDirection.get(d);
            int count=o==null?0:o.getVehicleCount();
            // Weighted proportional allocation, bounded to 15..60 seconds.
            int seconds = total==0 ? 20 : Math.max(15,Math.min(60,(int)Math.round(15 + 45.0*count/Math.max(1,total))));
            String den=density(count);
            plans.save(new SignalPlan(intersectionId,d,seconds,count,den));
            result.add(new SignalPlanResponse(d,count,den,seconds));
        }
        return result;
    }
    public List<TrafficObservation> history(Long id) { return observations.findTop20ByIntersectionIdOrderByObservedAtDesc(id); }
    public List<SignalPlan> latestPlan(Long id) { return plans.findTop4ByIntersectionIdOrderByCreatedAtDesc(id); }
    public static String density(int count) { return count>=25?"HIGH":count>=10?"MEDIUM":"LOW"; }
}

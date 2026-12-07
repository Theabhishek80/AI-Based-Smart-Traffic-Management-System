package com.traffic.controller;
import com.traffic.dto.*;
import com.traffic.entity.*;
import com.traffic.service.TrafficService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/traffic")
public class TrafficController {
    private final TrafficService service;
    public TrafficController(TrafficService service){this.service=service;}
    @PostMapping("/observations") public TrafficObservation observe(@Valid @RequestBody ObservationRequest r){return service.saveObservation(r);}
    @PostMapping("/plan/{intersectionId}") public List<SignalPlanResponse> plan(@PathVariable Long intersectionId){return service.calculatePlan(intersectionId);}
    @GetMapping("/latest/{intersectionId}") public List<SignalPlan> latest(@PathVariable Long intersectionId){return service.latestPlan(intersectionId);}
    @GetMapping("/history/{intersectionId}") public List<TrafficObservation> history(@PathVariable Long intersectionId){return service.history(intersectionId);}
}

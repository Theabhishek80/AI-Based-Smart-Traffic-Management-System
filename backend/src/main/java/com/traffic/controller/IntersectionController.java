package com.traffic.controller;
import com.traffic.dto.IntersectionRequest;
import com.traffic.entity.Intersection;
import com.traffic.repository.IntersectionRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/intersections")
public class IntersectionController {
    private final IntersectionRepository repo;
    public IntersectionController(IntersectionRepository repo){this.repo=repo;}
    @GetMapping public List<Intersection> all(){return repo.findAll();}
    @PostMapping public Intersection create(@Valid @RequestBody IntersectionRequest r){return repo.save(new Intersection(r.name(),r.location()));}
}

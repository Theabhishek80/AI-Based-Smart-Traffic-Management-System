package com.traffic.service;
import com.traffic.entity.Intersection;
import com.traffic.repository.IntersectionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class SeedData {
    @Bean CommandLineRunner seed(IntersectionRepository repo) {
        return args -> {
            if (repo.count()==0) {
                repo.save(new Intersection("Vijay Nagar Demo Junction","Indore, Madhya Pradesh"));
                repo.save(new Intersection("Palasia Demo Junction","Indore, Madhya Pradesh"));
            }
        };
    }
}

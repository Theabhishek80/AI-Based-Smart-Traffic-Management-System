package com.traffic.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="intersections")
public class Intersection {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    private String location;
    private boolean active = true;
    private Instant createdAt = Instant.now();
    public Intersection() {}
    public Intersection(String name, String location) { this.name=name; this.location=location; }
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public Instant getCreatedAt(){return createdAt;}
}

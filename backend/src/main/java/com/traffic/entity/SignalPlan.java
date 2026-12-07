package com.traffic.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="signal_plans")
public class SignalPlan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long intersectionId;
    private String direction;
    private int greenSeconds;
    private int vehicleCount;
    private String density;
    private Instant createdAt=Instant.now();
    public SignalPlan() {}
    public SignalPlan(Long intersectionId,String direction,int greenSeconds,int vehicleCount,String density) {
        this.intersectionId=intersectionId; this.direction=direction; this.greenSeconds=greenSeconds; this.vehicleCount=vehicleCount; this.density=density;
    }
    public Long getId(){return id;} public Long getIntersectionId(){return intersectionId;} public String getDirection(){return direction;}
    public int getGreenSeconds(){return greenSeconds;} public int getVehicleCount(){return vehicleCount;} public String getDensity(){return density;} public Instant getCreatedAt(){return createdAt;}
}

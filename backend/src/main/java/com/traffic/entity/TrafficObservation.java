package com.traffic.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="traffic_observations")
public class TrafficObservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long intersectionId;
    private String direction;
    private int vehicleCount;
    private int cars;
    private int motorcycles;
    private int buses;
    private int trucks;
    private String density;
    private Instant observedAt = Instant.now();
    public TrafficObservation() {}
    public TrafficObservation(Long intersectionId,String direction,int vehicleCount,int cars,int motorcycles,int buses,int trucks,String density) {
        this.intersectionId=intersectionId; this.direction=direction; this.vehicleCount=vehicleCount; this.cars=cars; this.motorcycles=motorcycles; this.buses=buses; this.trucks=trucks; this.density=density;
    }
    public Long getId(){return id;} public Long getIntersectionId(){return intersectionId;} public String getDirection(){return direction;}
    public int getVehicleCount(){return vehicleCount;} public int getCars(){return cars;} public int getMotorcycles(){return motorcycles;}
    public int getBuses(){return buses;} public int getTrucks(){return trucks;} public String getDensity(){return density;} public Instant getObservedAt(){return observedAt;}
}

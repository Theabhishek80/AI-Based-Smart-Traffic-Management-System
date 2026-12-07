package com.traffic.dto;
public record SignalPlanResponse(String direction,int vehicleCount,String density,int greenSeconds) {}

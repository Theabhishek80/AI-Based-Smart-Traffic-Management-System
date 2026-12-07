# AI-Based Smart Traffic Management System
## Final-Year Major Project Report (Draft)

**Student name:** [Your name]  
**Enrollment number:** [Your enrollment number]  
**Degree:** B.Tech Computer Science & Engineering (AIML)  
**Institute:** [College name]  
**University:** [University name]  
**Project guide:** [Guide name]  
**Academic session:** [Year]

## Abstract
Urban traffic congestion leads to longer travel times, fuel wastage and increased emissions. This project presents an educational AI-based smart traffic management prototype that analyzes traffic observations at a four-way intersection and recommends adaptive green-signal durations. A computer-vision service can process uploaded road videos using a YOLO object-detection model to identify vehicle classes. A Java Spring Boot backend stores observations, calculates traffic density and generates signal plans. A React dashboard presents lane-level counts, signal recommendations and analytics. Spring AI provides an optional natural-language assistant for explaining traffic conditions. The system is designed as a software simulation and does not connect to real traffic-control hardware.

## 1. Introduction
Conventional fixed-time traffic signals allocate a predetermined duration to each direction. Such timing may not reflect changing traffic volumes. An adaptive approach can use observed vehicle counts to allocate more green time to busier approaches, subject to safe configured bounds. This prototype demonstrates the software workflow from video input and traffic observations to a signal recommendation.

## 2. Problem Statement
Fixed signal schedules may be inefficient when traffic demand varies throughout the day. A low-cost educational prototype is required to demonstrate vehicle observation, density classification, adaptive timing, historical storage and understandable monitoring.

## 3. Objectives
1. Build a web-based traffic monitoring dashboard.
2. Record vehicle counts by intersection and direction.
3. Classify traffic density into low, medium and high categories.
4. Calculate bounded adaptive green durations.
5. Demonstrate optional video-based vehicle detection.
6. Store observations and signal plans in MySQL.
7. Provide an optional AI assistant for traffic summaries.

## 4. Scope
The prototype supports configured intersections, four approach directions, manually entered or vision-service observations, a deterministic signal allocation algorithm, history retrieval and AI-assisted explanations. It is intended for academic demonstration only.

## 5. Technologies
- Java 21 and Spring Boot: REST API and business logic.
- Spring Data JPA and MySQL: persistence.
- React and Vite: user interface.
- Python, FastAPI, OpenCV and Ultralytics YOLO: optional video inference.
- Spring AI: optional language-model integration.
- Docker Compose: local database environment.

## 6. System Architecture
The React frontend sends requests to Spring Boot. The backend validates and stores observations through JPA repositories. For video analysis, the backend forwards the uploaded file to the Python vision service. The signal service calculates a bounded green-time recommendation for each approach. The optional AI endpoint uses Spring AI to generate explanations. The dashboard displays the resulting information.

## 7. Functional Modules
### 7.1 Intersection management
Lists configured intersections and allows a new intersection to be created through the API.

### 7.2 Traffic observation
Stores direction, vehicle count, class counts, density and observation timestamp.

### 7.3 Vehicle detection
The Python service accepts a video. If a YOLO weights file is configured, it samples frames and counts detections for common vehicle classes. Otherwise it returns clearly labelled mock data for interface demonstration.

### 7.4 Density classification
The current prototype classifies counts below 10 as low, 10–24 as medium and 25 or more as high. These thresholds are configurable design assumptions, not universal traffic engineering standards.

### 7.5 Adaptive signal allocation
The prototype calculates a green duration between 15 and 60 seconds using a proportional formula based on each direction's share of the observed total. When no vehicles are observed, it uses a 20-second default. A production controller would require additional safety constraints, pedestrian phases, yellow/all-red clearance intervals and certified engineering review.

### 7.6 AI assistant
When configured with an API key, Spring AI sends the user's question and current traffic counts to a language model for a concise explanation. AI output is advisory and does not control signals.

## 8. Database Design
The prototype uses three primary tables:
- `intersections`: name, location, active state and creation time.
- `traffic_observations`: intersection ID, direction, counts, density and timestamp.
- `signal_plans`: intersection ID, direction, recommended green seconds, count, density and timestamp.

## 9. Algorithm
Let `v_i` be the observed vehicle count for direction i and `V` be the sum of counts for all four directions. The prototype calculates:

`green_i = clamp(15, 60, round(15 + 45 * v_i / V))`

If V is zero, the default is 20 seconds. The function is a teaching heuristic; it is not a validated traffic-engineering control policy.

## 10. Testing
Complete this section after executing the application. Suggested tests:
1. Health endpoint returns UP.
2. Intersections are listed.
3. A valid observation is persisted.
4. Negative counts are rejected by validation.
5. Density thresholds classify expected test values.
6. Signal plan returns four directions.
7. History endpoint returns saved observations.
8. Vision service health endpoint responds.
9. Mock video detection returns explicitly labelled demo data.
10. AI endpoint explains missing configuration when no key is set.

Record actual results, dates and screenshots. Do not mark tests as passed until you run them.

## 11. Limitations
- Video detection counts sampled-frame detections and may count the same vehicle in multiple frames.
- Directional assignment is mocked in the current vision response; true directional counts require camera calibration and lane-region configuration.
- The algorithm does not model queue length, vehicle speed, pedestrians, emergency pre-emption or signal coordination.
- No hardware signal controller is connected.
- AI responses can be inaccurate and must be treated as advisory.

## 12. Future Scope
- Multi-object tracking to count unique vehicles.
- Lane-specific camera calibration and polygon regions.
- Queue-length estimation and speed measurement.
- Pedestrian crossing phases and emergency vehicle detection.
- Historical demand forecasting.
- Multi-intersection coordination.
- Role-based authentication, audit logs and deployment monitoring.
- Evaluation on a labelled dataset with precision, recall and mAP metrics.

## 13. Conclusion
The project demonstrates an end-to-end educational prototype integrating web development, backend engineering, database persistence and computer vision. It illustrates how traffic observations can be converted into understandable adaptive signal recommendations. Real-world use would require extensive validation, safety engineering and approval from the relevant traffic authorities.

## References
- Spring Boot documentation: https://docs.spring.io/spring-boot/
- Spring AI documentation: https://docs.spring.io/spring-ai/reference/
- React documentation: https://react.dev/
- FastAPI documentation: https://fastapi.tiangolo.com/
- Ultralytics documentation: https://docs.ultralytics.com/
- OpenCV documentation: https://docs.opencv.org/

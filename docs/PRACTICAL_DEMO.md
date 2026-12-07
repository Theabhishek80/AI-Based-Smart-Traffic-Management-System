# Practical Demonstration Checklist

1. Start MySQL (or `docker compose up -d mysql`).
2. Start the Python vision API on port 8001.
3. Start Spring Boot on port 8080.
4. Start React on port 5173.
5. Show the dashboard and seeded demo intersections.
6. Change the four directional vehicle counts.
7. Calculate the adaptive signal plan and explain the 15–60 second bounds.
8. Refresh the page and show the latest persisted signal plan.
9. Upload a short road video. Explain the difference between mock mode and YOLO mode.
10. Configure the AI API key (if available) and ask for a traffic summary.
11. Explain the limitations: no real traffic signal control, no unique-object tracking in the current prototype, and no validated field accuracy.

## Questions to prepare
- Why is Spring Boot used?
- Why is Python used for computer vision?
- What is object detection?
- What is YOLO?
- What is traffic density?
- How is green time calculated?
- Why use MySQL?
- What is REST API?
- What is Spring AI?
- What are the limitations of the prototype?

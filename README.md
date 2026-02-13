# SmartLoad Optimization API

Optimal truck load planning service that selects the best combination of orders
to maximize revenue while respecting:

✔ Weight limits  
✔ Volume limits  
✔ Hazmat compatibility  
✔ Same route (lane)  
✔ Date validity

Built using Spring Boot (Java 21).

---

## Tech Stack
- Java 21
- Spring Boot
- Maven
- Docker

---

## How to run

### Clone repo
git clone <your-github-link>
cd smartload

### Run using Docker
docker compose up --build

Service runs at:
http://localhost:8080

---

## Health check
curl http://localhost:8080/actuator/health

---

## Optimize request
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
-H "Content-Type: application/json" \
-d @sample-request.json

---

## Performance
Uses optimized search to handle up to 22 orders under 2 seconds.

Time complexity: O(2^n)

---

## Design
- Controller → REST layer
- Service → business logic
- Engine → optimization algorithm
- Validator → request validation
- Exceptions → clean error handling

---

## Notes
- Stateless
- No database
- In-memory only
- Money handled using long (cents)

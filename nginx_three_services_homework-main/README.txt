NGINX + 3 SERVICES (BEGINNER HOMEWORK)
=======================================

Project:
- Nginx is the reverse proxy.
- There are 3 backend services: service1, service2, service3.
- Docker Compose starts all containers.
- Nginx routes browser requests to the correct service.

REQUIREMENTS
-----------
Install Docker Desktop and make sure Docker is running.

RUN
---
1. Extract this ZIP file.
2. Open the extracted folder in VS Code.
3. Open Terminal in this folder (the folder containing docker-compose.yml).
4. Run:

   docker compose up -d

5. Open these URLs in your browser:

   Main page: http://localhost:8080/
   Service 1: http://localhost:8080/service1/
   Service 2: http://localhost:8080/service2/
   Service 3: http://localhost:8080/service3/

CHECK CONTAINERS
----------------
Run:

   docker compose ps

STOP
----
Run:

   docker compose down

HOW IT WORKS
------------
Browser -> Nginx (port 8080)
                 |
                 +--> /service1/ -> service1 container
                 +--> /service2/ -> service2 container
                 +--> /service3/ -> service3 container

Nginx uses proxy_pass to forward each URL path to its backend service.
The backend containers are only reachable inside the Docker Compose network.

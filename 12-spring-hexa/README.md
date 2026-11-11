# First Hexa-Setup

Post service with comments in a hexagonal architecture: REST and gRPC as ingoing adapters, JPA and MQTT as outgoing adapters.

## Usage / Requires Mosquitto

Start Mosquitto-Service with Docker: `docker-compose up` or `docker-compose up -d` as background service.

Start the application with Java 21: `mvn spring-boot:run`. The website is available at http://localhost:8080/, example requests are in `test.http`.

# AI Devs Agent

Modular AI Agent Framework built with Spring Boot and Spring AI.

## Requirements
- Java 25
- Maven (or use the included wrapper `./mvnw`)

## How to Run

You can run the application directly using the Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Alternatively, you can build the executable jar and run it:

```bash
# Build the application
./mvnw clean package -DskipTests

# Run the jar
java -jar target/agent-0.0.1-SNAPSHOT.jar
```

## Running Tests

To execute the test suite:

```bash
./mvnw test
```

## Configuration

Standard Spring Boot properties can be configured in `src/main/resources/application.properties` (or `application.yml`). You may need to provide your OpenAI API key or other credentials depending on your setup:

```properties
spring.ai.openai.api-key=YOUR_API_KEY
```

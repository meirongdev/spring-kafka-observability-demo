.PHONY: all build clean format check-format lint test run up down

# Default target
all: build

# Build the application
build:
	./mvnw clean package

# Format code
format:
	./mvnw spotless:apply

# Check code formatting (for CI)
check-format:
	./mvnw spotless:check

# Static analysis (Linting)
lint:
	./mvnw checkstyle:check spotbugs:check pmd:check

# Run tests
test:
	./mvnw test

# Run application locally
run:
	./mvnw spring-boot:run

# Start Docker environment
up:
	docker-compose up -d

# Stop Docker environment
down:
	docker-compose down

# Router - Intelligent Payment Routing System

A sophisticated Spring Boot application that provides intelligent routing of payment requests to multiple payment hosts based on configurable rules, algorithms, and real-time metrics.

## Overview

The Router system intelligently distributes payment traffic across multiple payment providers (hosts) using advanced filtering and load balancing algorithms. It supports volume-split routing, region-based filtering, payment method compatibility, and dynamic configuration updates.

## Key Features

- **Multiple Routing Algorithms**: Smooth Weighted Round Robin (recommended) and Weighted Random
- **Intelligent Filtering**: Region, payment method, stability, and amount availability filters
- **Volume Split Support**: Precise traffic distribution ratios between hosts
- **Dynamic Configuration**: Real-time updates to routing rules, host weights, and algorithms
- **RESTful API**: Comprehensive endpoints for routing, configuration, and monitoring
- **Production Ready**: Built with Spring Boot, designed for high availability and performance

## Routing Concepts

### Core Components

1. **Hosts**: Payment providers (e.g., Stripe, PayPal) with attributes like region, weight, stability, and available amount
2. **Filters**: Rule-based filtering to determine eligible hosts for each request
3. **Algorithms**: Load balancing strategies for selecting the best host from eligible candidates
4. **Rules**: Configurable filtering logic applied in priority order

### Filtering Pipeline

Requests pass through a series of configurable filters in priority order:

1. **Mandate Filter**: Validates payment host mandates and compatibility
2. **Active Host Filter**: Ensures the host is active and operational
3. **Stability Filter**: Excludes hosts below stability threshold
4. **Available Balance Filter**: Ensures host has sufficient funds for the transaction
5. **Payment Method Filter**: Validates payment method compatibility
6. **Success Rate Filter**: Filters based on host success rates

### Routing Algorithms

The system supports multiple algorithms for final host selection:

- **Smooth Weighted Round Robin (SWRR)**: Recommended for production. Provides smooth, weight-aware distribution
- **Weighted Random**: Random selection with weights (primarily for testing)


## Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.6+

### Running the Application

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd router
   ```

2. Run with Maven:
   ```bash
   ./mvnw spring-boot:run
   ```

3. The application will start on `http://localhost:8080`

### Basic Usage

Route a payment request:
```bash
curl -X POST http://localhost:8080/api/v1/payment-routing/route \
  -H "Content-Type: application/json" \
  -d '{
    "paymentMethodId": "cc",
    "region": "US",
    "amount": 100.00,
    "customerId": "cust-123",
    "orderId": "order-456"
  }'
```

## API Documentation

Comprehensive API documentation is available in [API_DOCUMENTATION.md](API_DOCUMENTATION.md), including:

- Routing endpoints (`POST /api/v1/payment-routing/route`)
- Configuration management (hosts, rules, algorithms)
- Real-time updates (stability, volume splits, available amounts)
- Refresh capabilities for external configuration sync

## Project Structure

```
router/
├── src/main/java/com/gomobi/router/
│   ├── RouterApplication.java          # Main Spring Boot application
│   ├── api/                            # REST API controllers
│   │   ├── HostController.java         # Host management endpoints
│   │   └── PaymentRoutingController.java # Payment routing endpoints
│   ├── common/                         # Shared constants and DTOs
│   │   ├── constants/                  # Enums and constants
│   │   └── dto/                        # Data transfer objects
│   │       ├── internal/               # Internal DTOs
│   │       └── request/                # Request DTOs
│   ├── domain/                         # Domain models
│   │   ├── Host.java                   # Payment host model
│   │   └── model/                      # Additional models
│   ├── orchestration/                  # Orchestration logic
│   │   ├── Orchestrator.java           # Orchestrator interface
│   │   └── PaymentRoutingOrchestrator.java # Payment routing orchestrator
│   ├── properties/                     # Configuration properties
│   │   ├── HostProperty.java           # Host properties
│   │   └── RoutingProperties.java      # Routing properties
│   ├── registry/                       # Registry components
│   │   ├── AlgorithmRegistry.java      # Algorithm registry
│   │   ├── InMemoryPaymentProviderRegistry.java # In-memory provider registry
│   │   ├── PaymentProviderRegistry.java # Provider registry interface
│   │   └── WeightStateRegistry.java    # Weight state registry
│   ├── routing/                        # Routing algorithms
│   │   ├── RoutingAlgorithm.java       # Algorithm interface
│   │   ├── RoutingAlgorithmSelector.java # Algorithm selector
│   │   ├── SmoothWeightedRoundRobinAlgorithm.java # SWRR algorithm
│   │   ├── StrategyQualifier.java      # Strategy qualifier
│   │   └── WeightedRandomAlgorithm.java # Weighted random algorithm
│   ├── rules/                          # Filtering rules
│   │   ├── ActiveHostFilter.java       # Active host filter
│   │   ├── AvailableBalanceFilter.java # Available balance filter
│   │   ├── FilterQualifier.java        # Filter qualifier
│   │   ├── PaymentHostFilter.java      # Payment host filter
│   │   ├── PaymentMethodFilter.java    # Payment method filter
│   │   ├── RoutingFilterEngine.java    # Filter engine
│   │   ├── StabilityFilter.java        # Stability filter
│   │   └── SuccessRateFilter.java      # Success rate filter
│   └── service/                        # Business services
│       └── HostDataService.java        # Host data service
├── src/main/resources/
│   ├── application.yaml                # Application configuration
│   └── application-local.yaml          # Local environment config
└── target/                             # Build output
```

## Technologies Used

- **Java 21**: Programming language
- **Spring Boot 4.0.6**: Framework for building the application
- **Spring Web MVC**: RESTful web services
- **Maven**: Build and dependency management
- **Lombok**: Code generation for boilerplate

## Configuration

The application uses YAML configuration files:

- `application.yaml`: Default configuration
- `application-local.yaml`: Local development overrides

Key configuration areas:
- Server port and context path
- Logging levels
- Default routing rules and algorithm
- Initial host configurations

## Development

### Building

```bash
./mvnw clean compile
```

### Testing

```bash
./mvnw test
```

### Packaging

```bash
./mvnw clean package
```

## Algorithm Selection Guide

| Use Case | Recommended Algorithm | Reason |
|----------|----------------------|---------|
| Production payment routing | Smooth Weighted Round Robin | Weight-aware, smooth distribution, predictable |
| Testing/development | Weighted Random | Simple, weight-aware random selection |

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## Support

For questions or issues:
- Check the [API Documentation](API_DOCUMENTATION.md)
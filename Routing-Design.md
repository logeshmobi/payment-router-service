# Payment Router Service: Routing Filters, Algorithms, and Design Patterns

## Overview

The Payment Router Service is a Spring Boot application designed to route payment requests to appropriate hosts based on configurable rules and algorithms. This document describes the routing filters, decision algorithms (including Smooth Weighted Round-Robin - SWRR), and the design patterns employed in the system.

## Routing Filters

Routing filters are used to narrow down the list of candidate hosts before applying a selection algorithm. Filters are executed in a configurable sequence based on the payment method.

### Filter Interface

All filters implement the `PaymentHostFilter` interface:

```java
public interface PaymentHostFilter {
    void filter(FilterContext filterContext);
    RoutingFilterStep step();
}
```

### Available Filters

1. **ActiveHostFilter**
   - **Purpose**: Removes inactive hosts from the candidate list.
   - **Step**: `ACTIVE_HOST`
   - **Logic**: Filters out hosts where `host.isActive()` returns false.

2. **AvailableBalanceFilter**
   - **Purpose**: Ensures hosts have sufficient balance for payout requests.
   - **Step**: `AVAILABLE_BALANCE`
   - **Logic**: Removes hosts where `request.getAmount() > host.getAvailableBalance()`.

3. **PaymentMethodFilter**
   - **Purpose**: Filters hosts based on supported payment methods.
   - **Step**: `PAYMENT_METHOD`
   - **Logic**: (Implementation details not fully specified in current codebase)

4. **StabilityFilter**
   - **Purpose**: Filters based on host stability metrics.
   - **Step**: `STABILITY`
   - **Logic**: (Implementation details not fully specified in current codebase)

5. **SuccessRateFilter**
   - **Purpose**: Filters hosts based on success rate.
   - **Step**: `SUCCESS_RATE`
   - **Logic**: Not implemented yet (throws `UnsupportedOperationException`)

### Filter Engine

The `RoutingFilterEngine` orchestrates the execution of filters:

- Filters are mapped by `RoutingFilterStep` in a registry.
- Execution order is determined by configuration in `RoutingProperties` for each payment method.
- Filters modify a shared `FilterContext` containing the request and a mutable list of filtered hosts.

## Decision Algorithms

Decision algorithms select a single host from the filtered candidate list. The system uses the Strategy pattern to support multiple algorithms.

### Algorithm Interface

All algorithms implement `RoutingAlgorithm`:

```java
public interface RoutingAlgorithm {
    Host select(List<Host> candidates);
    RoutingStrategy strategy();
    default void validate(List<Host> candidates) { ... }
}
```

### Implemented Algorithms

1. **Smooth Weighted Round-Robin (SWRR)**
   - **Strategy**: `SMOOTH_WEIGHTED_ROUND_ROBIN`
   - **Purpose**: Distributes traffic proportionally to host weights while avoiding bursty behavior.
   
   **Algorithm Details**:
   - Each host has a `currentWeight` maintained in `WeightStateRegistry`.
   - **Increase**: Add effective weight to current weight for all candidates.
   - **Select**: Choose the host with the highest current weight.
   - **Penalise**: Subtract total weight from the selected host's current weight.
   
   **Example** (Hosts A:5, B:1, C:1):
   ```
   Round | Before increase | After increase | Selected | After penalise
   ------+-----------------+----------------+----------+---------------
   1     | A=0, B=0, C=0   | A=5, B=1, C=1  | A        | A=-2, B=1, C=1
   2     | A=-2, B=1, C=1  | A=3, B=2, C=2  | A        | A=-4, B=2, C=2
   ...
   ```
   - **Complexity**: O(n) time, O(n) space per selection.
   - **State Management**: Uses external registry for persistence across calls.

2. **Weighted Random**
   - **Strategy**: `WEIGHTED_RANDOM`
   - **Status**: Not implemented (returns null).

### Algorithm Selection

The `RoutingAlgorithmSelector` chooses the appropriate algorithm based on:
- Payment method configuration in `RoutingProperties`.
- Maps `RoutingStrategy` to `RoutingAlgorithm` instances.

## Design Patterns

The system employs several design patterns for modularity and extensibility:

### 1. Strategy Pattern
- **Usage**: Routing algorithms (`RoutingAlgorithm` interface with multiple implementations).
- **Benefits**: Easy to add new algorithms without modifying existing code.
- **Example**: `SmoothWeightedRoundRobinAlgorithm`, `WeightedRandomAlgorithm`.

### 2. Chain of Responsibility Pattern
- **Usage**: Routing filters executed in sequence.
- **Benefits**: Flexible filter ordering and easy addition of new filters.
- **Example**: `RoutingFilterEngine` executes filters based on configuration.

### 3. Registry Pattern
- **Usage**: Centralized storage for algorithms, filters, and state.
- **Benefits**: Decouples object creation and usage, enables runtime configuration.
- **Examples**: 
  - `AlgorithmRegistry` for routing algorithms.
  - `WeightStateRegistry` for SWRR state.
  - `InMemoryPaymentProviderRegistry` for host data.

### 4. Orchestrator Pattern
- **Usage**: `PaymentRoutingOrchestrator` coordinates the entire routing process.
- **Benefits**: Centralizes complex workflows, improves testability.
- **Responsibilities**: Validates requests, executes filters, selects hosts, updates balances.

### 5. Factory Pattern (Implicit)
- **Usage**: Spring's dependency injection creates filter and algorithm instances.
- **Benefits**: Manages object lifecycle and dependencies.

## Architecture Flow

1. **Request Reception**: `PaymentRoutingController` receives routing requests.
2. **Orchestration**: `PaymentRoutingOrchestrator` coordinates the process.
3. **Filtering**: `RoutingFilterEngine` applies configured filters in order.
4. **Selection**: `RoutingAlgorithmSelector` picks the algorithm and selects a host.
5. **Response**: Selected host is returned, balances updated for payouts.

## Configuration

- Filters and algorithms are configured per payment method in `RoutingProperties`.
- Host weights and states are managed via registries.
- Supports dynamic reconfiguration without code changes.

This design ensures scalability, maintainability, and ease of extension for future routing requirements.</content>
<parameter name="filePath">D:\COMPASS\Host Router\v2\payment-router-service\Routing-Design.md

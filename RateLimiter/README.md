# Rate Limiter - Low-Level Design

## 1. Problem

Control how many requests a user can make within a time window.

Requirements:

- Apply limits per user, not globally
- Support different limits for different user tiers
- Support multiple rate-limiter algorithms
- Handle concurrent requests safely
- Return `true` for allowed requests and `false` for blocked requests

## 2. Implemented Design

| Tier | Algorithm | Limit |
|---|---|---|
| `FREE` | Fixed Window | 10 requests / 60 seconds |
| `PREMIUM` | Token Bucket | 120 tokens / 60-second refill period |

```text
Request
  -> RateLimiterService
  -> find limiter from UserTier
  -> limiter.allowRequest(userId)
  -> allowed or blocked
```

## 3. Core Responsibilities

| Class | Responsibility |
|---|---|
| `User` | Identifies a user and their tier |
| `RateLimitConfig` | Stores `maxRequests` and `windowInSeconds` |
| `RateLimiter` | Common abstraction for all algorithms |
| `FixedWindowRateLimiter` | Counts requests in discrete time windows |
| `TokenBucketRateLimiter` | Grants and refills per-user tokens |
| `RateLimiterFactory` | Creates the selected limiter implementation |
| `RateLimiterService` | Registers tier-specific limits and routes requests |

## 4. Fixed Window

The time line is divided into fixed, non-overlapping windows:

```text
windowId = (currentTimeMillis / 1000) / windowInSeconds
```

For each `userId`:

- No state or new window: start a count of `1`
- Existing state in the same window:
  - Increment if count is below `maxRequests`
  - Reject otherwise

State example:

```text
user1 -> WindowState(windowId=100, count=7)
```

Advantages:

- Simple
- Low memory and processing cost

Disadvantages:

- Boundary burst: traffic at the end of one window and the start of the next can overlap
- Not the smoothest distribution of traffic

## 5. Token Bucket

Each user has a bucket with capacity `maxRequests`.

Rules:

- A request consumes one token
- Rejected when the bucket has zero tokens
- Tokens refill periodically
- Bucket size never exceeds capacity

For a `120 / 60` configuration, the implementation calculates a refill interval of:

```text
maxRequests / windowInSeconds = 120 / 60 = 2 seconds
```

This adds one token every 2 seconds.

Advantages:

- Allows controlled bursts up to bucket capacity
- Smoothly regulates long-term request rate

Disadvantages:

- More implementation and scheduling overhead
- Integer refill calculation is unsuitable when `maxRequests < windowInSeconds`

## 6. Challenges and Solutions

| Challenge | Solution |
|---|---|
| Prevent users from sharing quota | Store state by `userId` |
| Apply different limits by tier | Map `UserTier` to a configured `RateLimiter` |
| Add algorithms independently | Use a common `RateLimiter` abstraction and factory |
| Avoid concurrent over-admission | Update per-user state atomically with `ConcurrentHashMap.compute(...)` |
| Reset fixed-window state | Replace state when `windowId` advances |
| Refill user tokens | Schedule per-user refill tasks and cap bucket size |
| Fail for an unsupported tier | Throw `IllegalArgumentException` instead of default-allowing |

## 7. Concurrency

Fixed Window updates are atomic:

```java
windows.compute(userId, (id, state) -> {
    // calculate next window state
    return state;
});
```

Token Bucket consumption and refill are also atomic `ConcurrentHashMap.compute(...)` operations.

Why this matters:

- Two threads cannot independently read the same token/counter
- The limit update and admission decision occur as one map operation
- The same final result is used for the request decision

`Main.checkConcurrency(...)` uses a `CyclicBarrier` to release 20 concurrent requests. With the free-user limit of 10, exactly 10 should pass and 10 should be blocked.

## 8. Architecture

```mermaid
classDiagram
    class RateLimiterService {
        -Map~UserTier, RateLimiter~ rateLimiters
        +allowRequest(User) boolean
    }
    class RateLimiter {
        <<abstract>>
        +allowRequest(String) boolean
    }
    class FixedWindowRateLimiter
    class TokenBucketRateLimiter
    class RateLimiterFactory
    class RateLimitConfig
    class User

    RateLimiterService --> User
    RateLimiterService --> RateLimiter
    RateLimiterService --> RateLimiterFactory
    RateLimiter <|-- FixedWindowRateLimiter
    RateLimiter <|-- TokenBucketRateLimiter
    RateLimiter --> RateLimitConfig
```

## 9. Request Flow

```mermaid
sequenceDiagram
    participant App
    participant Service as RateLimiterService
    participant Limiter as RateLimiter
    participant State as Per-user state

    App->>Service: allowRequest(User)
    Service->>Service: find limiter by tier
    Service->>Limiter: allowRequest(userId)
    Limiter->>State: atomic update
    State-->>Limiter: allowed / blocked
    Limiter-->>Service: boolean
    Service-->>App: boolean
```

## 10. Extending the System

To add a new algorithm:

1. Add a value to `RateLimiterType`
2. Create a `RateLimiter` subclass
3. Implement `allowRequest(String userId)`
4. Register it in `RateLimiterFactory`
5. Associate it with a tier in `RateLimiterService`

## 11. Production Considerations

This implementation is process-local:

- State is lost on restart
- Separate service instances do not share limits
- System clock controls window rollover
- Token refill uses in-process scheduled tasks

For production, store counters/buckets in a shared system such as Redis and perform the limit check plus state update atomically or in a Lua script.

## 12. Running

```bash
mvn -pl RateLimiter compile
java -cp RateLimiter/target/classes com.ratelimiter.Main
```

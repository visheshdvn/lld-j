package com.ratelimiter.limiter;

import com.ratelimiter.enums.RateLimiterType;
import com.ratelimiter.model.RateLimitConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenBucketRateLimiter extends RateLimiter
{
	private record BucketState(double tokens, long lastRefillNanos) {}

	private static final double NANOS_PER_SECOND = 1_000_000_000.0;

	private final Map<String, BucketState> buckets = new ConcurrentHashMap<>();
	private final double windowNanos;

	public TokenBucketRateLimiter(RateLimitConfig config)
	{
		super(config, RateLimiterType.TOKEN_BUCKET);
		this.windowNanos = config.getWindowInSeconds() * NANOS_PER_SECOND;
	}

	@Override
	public boolean allowRequest(String userId)
	{
		AtomicBoolean allowed = new AtomicBoolean(false);

		buckets.compute(userId, (id, state) -> {
			long now = System.nanoTime();
			int capacity = config.getMaxRequests();

			if (state == null) {
				// first request for user: start with a full bucket and consume one token
				allowed.set(true);
				return new BucketState(capacity - 1.0, now);
			}

			long elapsedNanos = Math.max(0L, now - state.lastRefillNanos());
			double tokensToAdd = (elapsedNanos * (double) capacity) / windowNanos;
			double availableTokens = Math.min(capacity, state.tokens() + tokensToAdd);

			if (availableTokens >= 1.0) {
				allowed.set(true);
				return new BucketState(availableTokens - 1.0, now);
			}

			return new BucketState(availableTokens, now);
		});

		return allowed.get();
	}
}
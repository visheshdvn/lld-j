package com.ratelimiter.service;

import com.ratelimiter.enums.RateLimiterType;
import com.ratelimiter.enums.UserTier;
import com.ratelimiter.factory.RateLimiterFactory;
import com.ratelimiter.limiter.RateLimiter;
import com.ratelimiter.model.RateLimitConfig;
import com.ratelimiter.model.User;

import java.util.HashMap;
import java.util.Map;

public class RateLimiterService
{
	private final Map<UserTier, RateLimiter> rateLimiters = new HashMap<>();

	public RateLimiterService() {
		rateLimiters.put(
				UserTier.FREE,
				RateLimiterFactory.createRateLimiter(
						RateLimiterType.FIXED_WINDOW,
						new RateLimitConfig(10, 60)
				)
		);

		rateLimiters.put(
				UserTier.PREMIUM,
				RateLimiterFactory.createRateLimiter(
						RateLimiterType.TOKEN_BUCKET,
						new RateLimitConfig(120, 60)
				)
		);
	}

	public boolean allowRequest(User user) {
		RateLimiter limiter = rateLimiters.get(user.getTier());
		if (limiter == null) {
			throw new IllegalArgumentException("No limiter configured for tier: " + user.getTier());
		}
		return limiter.allowRequest(user.getUserId());
	}
}

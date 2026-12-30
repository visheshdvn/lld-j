package com.ratelimiter.factory;

import com.ratelimiter.enums.RateLimiterType;
import com.ratelimiter.limiter.FixedWindowRateLimiter;
import com.ratelimiter.limiter.RateLimiter;
import com.ratelimiter.limiter.TokenBucketRateLimiter;
import com.ratelimiter.model.RateLimitConfig;

public class RateLimiterFactory
{
	public static RateLimiter createRateLimiter(RateLimiterType type, RateLimitConfig config) {
		return switch(type) {
			case FIXED_WINDOW -> new FixedWindowRateLimiter(config);
			case TOKEN_BUCKET -> new TokenBucketRateLimiter(config);
			default -> null;
		};
	}
}

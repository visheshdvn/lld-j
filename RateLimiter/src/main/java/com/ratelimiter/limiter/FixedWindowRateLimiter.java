package com.ratelimiter.limiter;

import com.ratelimiter.enums.RateLimiterType;
import com.ratelimiter.model.RateLimitConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class FixedWindowRateLimiter extends RateLimiter
{
	private record WindowState(long windowId, int count) {}

	private final Map<String, WindowState> windows = new ConcurrentHashMap<>();

	public FixedWindowRateLimiter(RateLimitConfig config)
	{
		super(config, RateLimiterType.FIXED_WINDOW);
	}

	@Override
	public boolean allowRequest(String userId)
	{
		AtomicBoolean allowed = new AtomicBoolean(false);

		windows.compute(userId, (id, state) -> {
			long currentWindow = (System.currentTimeMillis() / 1000) / config.getWindowInSeconds();

			if (state == null || currentWindow > state.windowId()) {
				// first request for user or window expired: start a new window
				allowed.set(true);
				return new WindowState(currentWindow, 1);
			}

			if (state.count() < config.getMaxRequests()) {
				allowed.set(true);
				return new WindowState(state.windowId(), state.count() + 1);
			}

			return state;
		});

		return allowed.get();
	}
}

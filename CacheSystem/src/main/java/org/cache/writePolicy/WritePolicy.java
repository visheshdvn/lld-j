package org.cache.writePolicy;

import org.cache.storage.CacheStorage;
import org.cache.storage.DbStorage;

public interface WritePolicy<K, V>
{
	/**
	 * Write a key/value pair to both cache storage and DB storage concurrently.
	 * This is write‑through policy.
	 */
	void write(K key, V value, CacheStorage<K, V> cacheStorage, DbStorage<K, V> dbStorage) throws Exception;
}

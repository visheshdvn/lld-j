package org.cache.storage.impl.cache;

import org.cache.storage.CacheStorage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCacheStorage<K, V> implements CacheStorage<K, V>
{
    private final Map<K, V> cache;
    private final int capacity;

    public InMemoryCacheStorage(int capacity)
    {
        this.cache = new ConcurrentHashMap<>(capacity);
        this.capacity = capacity;
    }

    @Override
    public void put(K key, V value) throws Exception
    {
//        TODO: check for size constraint
        cache.put(key, value);
    }

    @Override
    public V get(K key) throws Exception
    {
        if (!cache.containsKey(key)) {
            throw new Exception("(cannot get) Key not present in cache: " + key);
        }
        return cache.get(key);
    }

    @Override
    public V remove(K key) throws Exception
    {
        if (!cache.containsKey(key)) {
            throw new Exception("(cannot remove) Key not present in cache: " + key);
        }

        V value = cache.get(key);
        cache.remove(key);
        return value;
    }

    @Override
    public boolean containsKey(K key) throws Exception
    {
        return this.cache.containsKey(key);
    }

    @Override
    public int size() throws Exception
    {
        return this.cache.size();
    }

    @Override
    public int getCapacity()
    {
        return this.capacity;
    }
}

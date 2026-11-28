package org.cache;

import org.cache.controllers.DLLController;
import org.cache.evictionPolicy.EvictionAlgorithm;
import org.cache.evictionPolicy.impl.LRUEvictionPolicy;
import org.cache.mainCache.Cache;
import org.cache.storage.CacheStorage;
import org.cache.storage.DbStorage;
import org.cache.storage.impl.cache.InMemoryCacheStorage;
import org.cache.storage.impl.db.SimpleDBStorage;
import org.cache.writePolicy.WritePolicy;
import org.cache.writePolicy.impl.WriteThroughPolicy;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        try {
            // Set a small capacity for the in-memory cache (e.g., 5 items)
            CacheStorage<String, String> cacheStorage = new InMemoryCacheStorage<>(5);
            // The underlying persistent store (DB storage) can be assumed to have large or unlimited capacity.
            DbStorage<String, String> dbStorage = new SimpleDBStorage<>();
            // Create the write-through policy (writes concurrently to both storages).
            WritePolicy<String, String> writePolicy = new WriteThroughPolicy<>();
            // Create the DLL Controller
            DLLController<String> dllController = new DLLController<>();
            // Create the LRU eviction algorithm.
            EvictionAlgorithm<String> evictionAlg = new LRUEvictionPolicy<>(dllController);
            // Create the cache with 4 executor threads to guarantee per-key ordering.
            Cache<String, String> cache = new Cache<>(cacheStorage, dbStorage, writePolicy, evictionAlg, 4);

            // Demonstrate write operations.
            cache.updateData("A", "Apple").join();
            cache.updateData("B", "Banana").join();
            cache.updateData("C", "Cherry").join();
            cache.updateData("D", "Durian").join();
            cache.updateData("E", "Elderberry").join();

            // At this point, the in-memory cache is at capacity.
            // The next write will trigger eviction (of the least recently used key) from the cache.
            cache.updateData("F", "Fig").join();

            // Demonstrate read operations.
            try {
                String valueA = cache.accessData("A").join();
                System.out.println("A: " + valueA);
            } catch(Exception e) {
                System.out.println("A is evicted or not found in cache.");
            }

            String valueF = cache.accessData("F").join();
            System.out.println("F: " + valueF);

            // Update an existing key and then read it to demonstrate read-your-own-writes.
            cache.updateData("B", "Blueberry").join();
            String valueB = cache.accessData("B").join();
            System.out.println("B: " + valueB);

            // Shut down executors when finished.
            cache.shutdown();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}

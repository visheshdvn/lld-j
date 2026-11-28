# Flow Diagram Prompt — Cache System LLD (Java)

Generate a comprehensive, multi-section flow diagram (or set of diagrams) for a **Low-Level Design of a Cache System** implemented in Java. The diagrams should cover the **class/component architecture**, the **runtime data flows for read and write operations**, the **eviction mechanism**, and the **concurrency model**. Use the exact class names, method names, and relationships described below.

---

## 1. System Overview — Component / Class Diagram

Show the following **interfaces** and their **concrete implementations**, grouped by package:

### Interfaces

| Interface | Package | Methods |
|---|---|---|
| `CacheStorage<K,V>` | `org.cache.storage` | `put(K,V)`, `get(K)`, `remove(K)`, `containsKey(K)`, `size()`, `getCapacity()` |
| `DbStorage<K,V>` | `org.cache.storage` | `write(K,V)`, `read(K)`, `delete(K)` |
| `WritePolicy<K,V>` | `org.cache.writePolicy` | `write(K, V, CacheStorage, DbStorage)` |
| `EvictionAlgorithm<K>` | `org.cache.evictionPolicy` | `keyAccessed(K)`, `evictKey()` |

### Concrete Implementations

| Class | Implements | Package | Internal Data Structure |
|---|---|---|---|
| `InMemoryCacheStorage<K,V>` | `CacheStorage<K,V>` | `org.cache.storage.impl.cache` | `ConcurrentHashMap<K,V>` + `int capacity` |
| `SimpleDBStorage<K,V>` | `DbStorage<K,V>` | `org.cache.storage.impl.db` | `ConcurrentHashMap<K,V>` (mock DB) |
| `WriteThroughPolicy<K,V>` | `WritePolicy<K,V>` | `org.cache.writePolicy.impl` | Uses `CompletableFuture.runAsync()` to write to cache and DB **concurrently**, then `allOf().join()` to block until both complete |
| `LRUEvictionPolicy<K>` | `EvictionAlgorithm<K>` | `org.cache.evictionPolicy.impl` | `DoublyLinkedList<K>` + `HashMap<K, DoublyLinkedListNode<K>>` |

### Supporting Data Structures

| Class | Package | Purpose |
|---|---|---|
| `DoublyLinkedList<K>` | `org.cache.storage.impl.cache` | Maintains LRU ordering. Head = least recently used, Tail = most recently used. Methods: `addNodeAtTail()`, `detachNode()`, `getHead()`, `removeHead()` |
| `DoublyLinkedListNode<K>` | `org.cache.storage.impl.cache` | Node with `value`, `next`, `prev` pointers |

### Orchestrator

| Class | Package | Dependencies |
|---|---|---|
| `Cache<K,V>` | `org.cache.mainCache` | Holds references to `CacheStorage`, `DbStorage`, `WritePolicy`, `EvictionAlgorithm`, and `KeyBasedExecutor`. Exposes `accessData(K)` and `updateData(K,V)` returning `CompletableFuture<V>`. |

### Concurrency Utility

| Class | Package | Purpose |
|---|---|---|
| `KeyBasedExecutor` | `org.cache.executors` | Maintains an **array** of `N` single-thread `ExecutorService` instances. Routes tasks for a given key to a **deterministic executor** using `Math.abs(key.hashCode() % numExecutors)`. This guarantees **per-key ordering** — all operations on the same key are serialized on the same thread. |

### Relationship arrows to show

- `Cache` **depends on** → `CacheStorage`, `DbStorage`, `WritePolicy`, `EvictionAlgorithm`, `KeyBasedExecutor`
- `WriteThroughPolicy` **receives** → `CacheStorage` and `DbStorage` as method parameters
- `LRUEvictionPolicy` **uses** → `DoublyLinkedList` and `DoublyLinkedListNode`
- `InMemoryCacheStorage` **implements** → `CacheStorage`
- `SimpleDBStorage` **implements** → `DbStorage`
- `WriteThroughPolicy` **implements** → `WritePolicy`
- `LRUEvictionPolicy` **implements** → `EvictionAlgorithm`

---

## 2. Write Flow — `Cache.updateData(K key, V value)`

Create a detailed flowchart for the **write/update** path. This is the most complex flow. Show the following steps as a decision-based flowchart:

```
START: updateData(key, value) called
  │
  ▼
KeyBasedExecutor routes task to executor[hash(key) % N]
  │
  ▼
DECISION: Does cacheStorage.containsKey(key)?
  │
  ├── YES (Update existing key)
  │     │
  │     ▼
  │   WriteThroughPolicy.write(key, value, cacheStorage, dbStorage)
  │     │
  │     ├── CompletableFuture.runAsync → cacheStorage.put(key, value)
  │     └── CompletableFuture.runAsync → dbStorage.write(key, value)
  │     │   (both run concurrently, joined with allOf().join())
  │     │
  │     ▼
  │   evictionAlgorithm.keyAccessed(key)
  │     │
  │     ▼
  │   LRU DLL: detach node → re-add at tail (mark as most recently used)
  │     │
  │     ▼
  │   RETURN CompletableFuture<null>
  │
  └── NO (New key insertion)
        │
        ▼
      DECISION: Is cacheStorage.size() >= cacheStorage.getCapacity()?
        │
        ├── YES (Cache full — eviction needed)
        │     │
        │     ▼
        │   evictionAlgorithm.evictKey()
        │     │
        │     ▼
        │   LRU DLL: get head node (LRU key) → remove head → remove from keyToNodeMap
        │     │
        │     ▼
        │   DECISION: Is executor index of evictedKey == executor index of current key?
        │     │
        │     ├── YES (same executor)
        │     │     │
        │     │     ▼
        │     │   cacheStorage.remove(evictedKey) — executed inline
        │     │
        │     └── NO (different executor)
        │           │
        │           ▼
        │         Submit cacheStorage.remove(evictedKey) to evictedKey's executor
        │         via keyBasedExecutor.submitTask() → join() to wait for completion
        │     │
        │     ▼
        │   (eviction complete, proceed to write)
        │
        └── NO (Cache has space)
              │
              ▼
      WriteThroughPolicy.write(key, value, cacheStorage, dbStorage)
        │
        ├── CompletableFuture.runAsync → cacheStorage.put(key, value)
        └── CompletableFuture.runAsync → dbStorage.write(key, value)
        │   (both run concurrently, joined with allOf().join())
        │
        ▼
      evictionAlgorithm.keyAccessed(key)
        │
        ▼
      LRU DLL: create new node → add at tail → put in keyToNodeMap
        │
        ▼
      RETURN CompletableFuture<null>
```

---

## 3. Read Flow — `Cache.accessData(K key)`

Create a simpler flowchart for the **read** path:

```
START: accessData(key) called
  │
  ▼
KeyBasedExecutor routes task to executor[hash(key) % N]
  │
  ▼
DECISION: Does cacheStorage.containsKey(key)?
  │
  ├── NO → Throw Exception("Key not found in cache")
  │
  └── YES
        │
        ▼
      evictionAlgorithm.keyAccessed(key)
        │
        ▼
      LRU DLL: detach node → re-add at tail (mark as most recently used)
        │
        ▼
      cacheStorage.get(key) → return value
        │
        ▼
      RETURN CompletableFuture<V>
```

**Note:** The current read flow does NOT fall back to the DB if the key is missing from cache — it simply throws an exception.

---

## 4. LRU Eviction Policy — Internal State Diagram

Show how the `DoublyLinkedList` and `HashMap<K, DoublyLinkedListNode<K>>` work together inside `LRUEvictionPolicy`:

- **`keyAccessed(key)`** (synchronized):
  - If key exists in `keyToNodeMap` → detach node from current position in DLL → re-add at tail
  - If key is new → create new `DoublyLinkedListNode(key)` → add at tail → put in `keyToNodeMap`

- **`evictKey()`** (synchronized):
  - Get head of DLL (least recently used)
  - If head is null → return null (nothing to evict)
  - Otherwise → get key from head node → remove head from DLL → remove key from `keyToNodeMap` → return evicted key

Show the DLL state visually: `HEAD (LRU) ←→ ... ←→ TAIL (MRU)`, with arrows showing node movement on access and removal on eviction.

---

## 5. Concurrency Model — KeyBasedExecutor Routing Diagram

Illustrate how `KeyBasedExecutor` guarantees per-key ordering:

- Show an array of `N` single-thread executors: `executor[0]`, `executor[1]`, ..., `executor[N-1]`
- Show multiple keys being mapped: `key.hashCode() % N → executor index`
- Example: Keys A, B, C arriving and being routed — if `hash("A") % 4 = 1` and `hash("C") % 4 = 1`, then both A and C operations go to `executor[1]` and are **serialized**
- Key insight to label: "All operations on the same key run on the same single thread → no locks needed for per-key data, ordering guaranteed"
- Also show that `WriteThroughPolicy` spawns **additional** `CompletableFuture.runAsync()` threads from within the executor task to perform concurrent writes to cache and DB

---

## 6. Write-Through Policy — Concurrent Write Detail

Show the internal concurrency of `WriteThroughPolicy.write()`:

```
WriteThroughPolicy.write(key, value, cacheStorage, dbStorage)
  │
  ├── Fork Thread 1: CompletableFuture.runAsync → cacheStorage.put(key, value)
  │
  ├── Fork Thread 2: CompletableFuture.runAsync → dbStorage.write(key, value)
  │
  ▼
CompletableFuture.allOf(cacheFuture, dbFuture).join()
  │
  ▼
Both writes confirmed — return to caller
```

Label that both writes happen in **parallel** on the common `ForkJoinPool`, and the calling thread **blocks** until both complete.

---

## Diagram Style Guidelines

- Use **boxes** for classes/components, **diamonds** for decisions, **rounded boxes** for start/end.
- Use **color coding** to distinguish layers:
  - 🟦 Blue: `Cache` orchestrator
  - 🟩 Green: Storage layer (`CacheStorage`, `DbStorage`)
  - 🟨 Yellow: Policy layer (`WritePolicy`, `EvictionAlgorithm`)
  - 🟪 Purple: Concurrency layer (`KeyBasedExecutor`, `CompletableFuture`)
  - 🟧 Orange: Data structures (`DoublyLinkedList`, `DoublyLinkedListNode`)
- Use **dashed lines** for async/concurrent operations
- Use **solid lines** for synchronous calls
- Label all edges with method names where applicable
- Group related classes by their package boundaries

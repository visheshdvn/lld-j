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

| Class | Implements | Package | Internal Data Structure / Role |
|---|---|---|---|
| `InMemoryCacheStorage<K,V>` | `CacheStorage<K,V>` | `org.cache.storage.impl.cache` | `ConcurrentHashMap<K,V>` + `int capacity` |
| `SimpleDBStorage<K,V>` | `DbStorage<K,V>` | `org.cache.storage.impl.db` | `ConcurrentHashMap<K,V>` (mock DB) |
| `WriteThroughPolicy<K,V>` | `WritePolicy<K,V>` | `org.cache.writePolicy.impl` | Uses `CompletableFuture.runAsync()` to write to cache and DB **concurrently**, then `allOf().join()` to block until both complete |
| `LRUEvictionPolicy<K>` | `EvictionAlgorithm<K>` | `org.cache.evictionPolicy.impl` | Delegates linked-list maintenance and lookup to `DLLController<K>` dependency |

### Controllers

| Class | Package | Purpose | Methods |
|---|---|---|---|
| `DLLController<K>` | `org.cache.controllers` | Encapsulates and manages the internal `DoublyLinkedList<K>` and node lookup `Map<K, DoublyLinkedListNode<K>>` (implemented as `HashMap`). Separates the responsibility of maintaining the linked list from the eviction policies, allowing data structure reuse and policy swapping. | `containsKey(K)`, `getNodeForKey(K)`, `addNewNode(K)`, `moveNodeToFirst(K)`, `getHead()`, `evictHead()` |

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
- `LRUEvictionPolicy` **depends on / delegates to** → `DLLController`
- `DLLController` **manages / uses** → `DoublyLinkedList` and `DoublyLinkedListNode`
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
  │   LRUEvictionPolicy checks dllController.containsKey(key) (true)
  │     │
  │     ▼
  │   dllController.moveNodeToFirst(key)
  │   (detach node from DLL → re-add at tail to mark as most recently used)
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
        │   LRUEvictionPolicy checks dllController.getHead() != null
        │     │
        │     ▼
        │   dllController.evictHead()
        │   (extract head key → dll.removeHead() → remove from keyToNodeMap → return evicted key)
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
      LRUEvictionPolicy checks dllController.containsKey(key) (false)
        │
        ▼
      dllController.addNewNode(key)
      (create new node → dll.addNodeAtTail() → put in keyToNodeMap)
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
      LRUEvictionPolicy checks dllController.containsKey(key) (true)
        │
        ▼
      dllController.moveNodeToFirst(key)
      (detach node from DLL → re-add at tail to mark as most recently used)
        │
        ▼
      cacheStorage.get(key) → return value
        │
        ▼
      RETURN CompletableFuture<V>
```

**Note:** The current read flow does NOT fall back to the DB if the key is missing from cache — it simply throws an exception.

---

## 4. Eviction Architecture & DLL Controller — Internal State Diagram

Show how `LRUEvictionPolicy` delegates data structure manipulation to `DLLController`, which manages the `DoublyLinkedList` and `Map<K, DoublyLinkedListNode<K>>`:

- **Separation of Concerns**:
  - `LRUEvictionPolicy`: Responsible for the eviction strategy and lifecycle decisions (e.g., handling key access notifications and eviction triggers). It does not directly initialize or mutate the linked list.
  - `DLLController`: Dedicated controller that encapsulates the `DoublyLinkedList<K>` and `HashMap<K, DoublyLinkedListNode<K>>`. Manages all node additions, removals, and movements. This separation allows multiple eviction algorithms or strategies to interact with the underlying data structure via the controller and enables runtime swapping of eviction policies without coupling them to list management.

- **`keyAccessed(key)`** (`LRUEvictionPolicy` — synchronized):
  - Checks `dllController.containsKey(key)`:
    - If key exists → calls `dllController.moveNodeToFirst(key)`: detaches the node from its current position in the DLL and re-adds it at the tail (marking it as most recently used).
    - If key is new → calls `dllController.addNewNode(key)`: creates a new `DoublyLinkedListNode(key)`, adds it at the tail, and maps it in `keyToNodeMap`.

- **`evictKey()`** (`LRUEvictionPolicy` — synchronized):
  - Calls `dllController.getHead()`:
    - If head is null → returns `null` (nothing to evict).
    - Otherwise → calls `dllController.evictHead()`: retrieves the key from the head node, removes the head from the DLL, removes the key from `keyToNodeMap`, and returns the evicted key.

Show the DLL state visually: `HEAD (LRU) ←→ ... ←→ TAIL (MRU)`, managed by `DLLController` with O(1) node lookups via `HashMap<K, DoublyLinkedListNode<K>>`.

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
  - 🟧 Orange: Data structures & Controllers (`DLLController`, `DoublyLinkedList`, `DoublyLinkedListNode`)
- Use **dashed lines** for async/concurrent operations
- Use **solid lines** for synchronous calls
- Label all edges with method names where applicable
- Group related classes by their package boundaries

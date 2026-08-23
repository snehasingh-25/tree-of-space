# Tree of Space — Locking System

## Part A — Basic Tree of Space

### Problem Statement

Given an N-ary tree containing `N` nodes, implement a tree-locking system supporting three operations:

### 1. `lock(node, userId)`

Lock the node if:

* The node itself is unlocked.
* None of its ancestors are locked.
* None of its descendants are locked.

Record the `userId` who acquired the lock.

### 2. `unlock(node, userId)`

Unlock the node only if:

* The node is currently locked.
* The same `userId` who acquired the lock is requesting the unlock.

### 3. `upgrade(node, userId)`

Upgrade is allowed only if:

* The node itself is unlocked.
* None of its ancestors are locked.
* At least one descendant is locked.
* Every locked descendant is locked by the same `userId`.

If valid:

1. Unlock all locked descendants.
2. Lock the target node for `userId`.

---

## Tree Construction

Node
 ├── name
 ├── parent
 ├── children
 ├── locked
 └── lockedBy

Tree
 ├── HashMap<String, Node>
 ├── lock()
 ├── unlock()
 └── upgrade()


The tree is constructed from:

* A list of node names given in level-order.
* A branching factor `m`, representing the maximum number of children per node.

For a node at index `i`:

```text
parentIndex = (i - 1) / m
```

using integer division.

---

## Part A — Complexity

Let:

* `N` = total number of nodes.
* `H` = height of the tree.
* `S` = number of nodes in the subtree being traversed.

| Operation         | Time Complexity |            Extra Space |
| ----------------- | --------------: | ---------------------: |
| Tree construction |          `O(N)` |                 `O(N)` |
| `lock()`          |      `O(H + S)` | `O(H)` recursion stack |
| `unlock()`        |          `O(1)` |                 `O(1)` |
| `upgrade()`       |      `O(H + S)` |                 `O(S)` |
| `printTree()`     |          `O(N)` |                 `O(H)` |

For a balanced `m`-ary tree:

```text
H = O(log_m N)
```

However, `S` can be `O(N)` in the worst case.

Therefore:

```text
lock()    → O(N) worst case
upgrade() → O(N) worst case
```

---

# Part B — Optimized + Concurrent Tree of Space

## Problem Statement

Extend the Part A implementation to support efficient locking operations under high concurrency.

The system should:

1. Avoid repeatedly traversing an entire subtree to determine whether locked descendants exist.
2. Maintain additional metadata to efficiently track locked descendants.
3. Preserve the correctness of `lock`, `unlock`, and `upgrade`.
4. Make operations thread-safe when multiple users/threads execute operations concurrently.
5. Prevent race conditions where multiple threads observe the same unlocked state and acquire conflicting locks.
6. Maintain all tree-locking invariants under concurrent execution.

---

## Why Do We Need Part B?

Part A answers:

> **Can we correctly implement the locking rules?**

Part B answers:

> **Can we make the system efficient and safe when many operations happen concurrently?**

### Performance Problem

In Part A, checking descendants requires DFS.

For example:

```text
lock(A)
   ↓
Traverse entire subtree
   ↓
Check whether any descendant is locked
```

If the subtree contains almost all `N` nodes:

```text
lock() → O(N)
```

This becomes expensive when:

* The tree is large.
* There are many lock requests.
* The same high-level nodes are frequently accessed.

### Concurrency Problem

Consider two threads:

```text
Thread 1                  Thread 2

check B unlocked
                          check B unlocked

check descendants
                          check descendants

lock B
                          lock B
```

Both threads may observe a valid state before either thread updates it.

This creates a **race condition**.

Therefore Part B needs to solve two separate problems:

```text
             Part B
                |
        +-------+-------+
        |               |
   Performance      Concurrency
        |               |
   Reduce subtree    Thread-safe
    traversal        operations
```

---

## Part B — Target Complexity

Let:

* `H` = height of the tree.
* `K` = number of locked descendants actually released during `upgrade()`.

Target complexity:

| Operation   | Target Time |
| ----------- | ----------: |
| `lock()`    |      `O(H)` |
| `unlock()`  |      `O(H)` |
| `upgrade()` |  `O(H + K)` |
| Space       |      `O(N)` |

For a balanced `m`-ary tree:

```text
H = O(log_m N)
```

Therefore approximately:

```text
lock()    → O(log N)
unlock()  → O(log N)
upgrade() → O(log N + K)
```

The `K` term is necessary because `upgrade()` must actually process and unlock the locked descendants.

---

## Evolution of the Solution

```text
Part A
------
Basic correctness
       ↓
Parent + children references
       ↓
DFS for descendant checks
       ↓
O(N) worst-case operations


Part B
------
Optimize descendant tracking
       ↓
Maintain additional metadata
       ↓
Reduce unnecessary subtree traversal
       ↓
Add synchronization
       ↓
Make state transitions atomic
       ↓
Support concurrent operations
```

### Interview Explanation

> I first implemented the functional requirements using straightforward ancestor and descendant traversal. After analyzing the complexity, I identified subtree traversal as the main bottleneck. The next step is to maintain additional metadata so that locked-descendant checks can be performed without scanning the entire subtree. Finally, because multiple users may perform operations concurrently, the locking state transitions must be synchronized to prevent race conditions and maintain the tree invariants.

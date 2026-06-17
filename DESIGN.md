DESIGN: Transaction Graph Node Explorer

Overview
--------
This document explains how data is loaded and how node responses are computed in the service.

Components
----------
- `GraphDataStore` (component)
  - Loads `transactions-graph.json` from classpath during `@PostConstruct` using Jackson's `ObjectMapper`.
  - Builds two in-memory structures:
    - `Map<String, GraphNode> graphNodeMap` — maps node id to node for O(1) lookup.
    - `Map<String, List<GraphNode>> childrenByParentId` — groups nodes by their `parentId` for fast child lookup.

- `GraphNodeService` (service)
  - `getNodeById(nodeId)` returns `NodeResponseDto` with computed fields: `level`, `parentChain`, `directChildren`, `nextLevelTransactions`, `isRoot`, and `isLeaf`.

Data Loading
------------
- On startup `GraphDataStore.init()` reads `/transactions-graph.json` from the classpath.
- The JSON is deserialized into a `GraphDataWrapper` containing a list of `GraphNode` objects.
- Each node is put into `graphNodeMap`.
- For each node, `childrenByParentId.computeIfAbsent(node.getParentId(), ...)` is used to populate children lists. Note: `null` parentId keys are stored as `null` in the map key — retrieving children for `null` should be handled carefully.

Computing Response Fields
-------------------------
- `node` — direct lookup in `graphNodeMap`.
- `parentChain` — computed by following `parentId` repeatedly from the node to the top.
  - Implementation uses a `Set<String> visited` while traversing parents to detect cycles.
  - Each parentId is inserted at index 0 of a list to produce chain from root → immediate parent.
- `level` — number of ancestors (length of `parentChain`).
- `directChildren` — from `childrenByParentId.getOrDefault(nodeId, emptyList())`.
- `nextLevelTransactions` — aggregate `transactions` from each direct child (if present).
- `isRoot` — `true` when `parentId` is null or parent is not found in `graphNodeMap`.
- `isLeaf` — `true` when `directChildren` is empty.

Handling Orphans and Missing Parents
-----------------------------------
- If a node's `parentId` references a non-existent id, the algorithm treats that node as effectively a root (parent not resolved).
- `childrenByParentId` will still contain entries keyed by that `parentId` if other nodes referenced it; those children remain retrievable by that parentId if/when the parent appears later.

Cycle Detection
---------------
- During parent traversal we maintain `visited` set of node IDs.
- If we encounter an ID already in `visited`, we throw `CycleDetectedException` to prevent infinite loops and to make the issue visible.
- Alternative approaches include:
  - Breaking the traversal and returning a partial parent chain with a warning flag.
  - Logging/reporting cycle nodes for offline remediation.

Scaling & Extensibility
-----------------------
- For small projects the current in-memory approach is simple and fast (O(1) node lookup).
- For larger graphs consider:
  - Persisting nodes in a database (SQL, NoSQL, or graph DB like Neo4j). Query parents/children via indexed lookups.
  - Lazy loading children/parents on demand rather than loading entire graph into memory.
  - Caching frequently requested nodes with TTL (e.g., Redis or Caffeine) to reduce DB hits.
  - Background job to incrementally update the in-memory index when the underlying data changes.
  - Add streaming ingestion for event-driven updates (Kafka) and update indices incrementally.

API Improvements
----------------
- Add `GET /api/graph/node/{id}?depth=2` to control how many levels of descendants to return.
- Add bulk endpoint `POST /api/graph/nodes/bulk` to request many nodes in one request.
- Add filtering, sorting, and pagination for children lists.

Operational Concerns
--------------------
- Validate the JSON during startup; fail fast with clear error when malformed.
- Provide health endpoints and metrics (e.g., node load time, number of nodes loaded).
- Add rate-limiting and authentication for production use.

Notes
-----
- The service currently throws `CycleDetectedException` on detection; `GlobalExceptionHandler` maps exceptions to HTTP responses.
- The `transactions-graph.json` must be packaged on the application's classpath (typically `src/main/resources`).

---
Design created by the development assistant.
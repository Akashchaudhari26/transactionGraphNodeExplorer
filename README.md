# Transaction Graph Node Explorer

Small Spring Boot app to explore transaction graph nodes and their relationships.

## Requirements
- Java 17
- Maven 3.6+
- Spring Boot 4.1.0 (declared in pom.xml)
- `transactions-graph.json` located at `src/main/resources/transactions-graph.json` (bundled on classpath)

## Build & Run
From project root:

```bash
mvn clean install
mvn spring-boot:run
```

Or build a JAR and run:

```bash
mvn clean package
java -jar target/transactionGraphNodeExplorer-0.0.1-SNAPSHOT.jar
```

Default server port: `8080` (can be changed in `src/main/resources/application.properties`).

## Endpoints
- GET `/api/graph/node/{id}` — returns node details, computed `level`, `parentChain`, direct children and next-level transactions.

Detailed endpoints

1) GET `/api/graph/node/{id}`

- Description: Retrieve a node and computed metadata.
- Path parameter: `id` (string) — the node id to fetch.
- Query parameter: `maxDepth` (int, optional) — how many ancestor levels to compute; default `1`, allowed `0..10`.
- Success: HTTP `200` with JSON `NodeResponseDto` (see Sample Response above).
- Errors: HTTP `404` if node not found; HTTP `400` for invalid `maxDepth`; HTTP `500` for cycle detection.

Example curl:

```bash
curl -sS "http://localhost:8080/api/graph/node/123?maxDepth=2" | jq
```

2) POST `/api/graph/node/{id}/children-transactions`

- Description: Retrieve the node response while filtering the aggregated transactions from the node's direct children.
- Path parameter: `id` (string) — node id.
- Body: JSON `TransactionFilter` with optional fields:
  - `minAmount` (number)
  - `maxAmount` (number)
  - `transactionType` (string)
- Success: HTTP `200` with JSON `NodeResponseDto` where `nextLevelTransactions` contains only transactions matching the filter.
- Errors: HTTP `404` if node not found; HTTP `400` for invalid filter input.

Example curl:

```bash
curl -sS -X POST \
  -H "Content-Type: application/json" \
  -d '{"minAmount":10.0,"maxAmount":1000.0,"transactionType":"TRANSFER"}' \
  "http://localhost:8080/api/graph/node/123/children-transactions" | jq
```

Example request in Postman: import [transaction-graph-node-explorer.postman_collection.json](transaction-graph-node-explorer.postman_collection.json).

## Sample Response
```json
{
  "node": {
    "id": "123",
    "parentId": "45",
    "name": "Alice",
    "transactions": [ /* ... */ ]
  },
  "level": 2,
  "parentChain": ["1","45"],
  "directChildren": [ /* array of node objects */ ],
  "nextLevelTransactions": [ /* aggregated transactions from direct children */ ],
  "isRoot": false,
  "isLeaf": false
}
```

## Error Handling
- If a node ID is not found: HTTP 404 with `NodeNotFoundException` (handled by `GlobalExceptionHandler`).
- If a cycle is detected while traversing parents: the service throws `CycleDetectedException` and returns HTTP 500 (or a controlled error as configured in `GlobalExceptionHandler`).

## Assumptions
- `transactions-graph.json` is a complete snapshot of the graph loaded into memory on startup.
- The graph is small enough to fit in memory for the current use-case.
- Parent references may be null or may reference absent nodes (treated as orphans/root).

## Next steps / Improvements
- Add pagination for children lists.
- Provide bulk endpoints for multiple IDs.
- Persist graph to a database for larger graphs and support incremental updates.
- Add authentication and rate-limiting for production deployments.

---
## Postman Collection
You can import the Postman collection to exercise the API:

- File: [transaction-graph-node-explorer.postman_collection.json](transaction-graph-node-explorer.postman_collection.json)
- Import into Postman: *File → Import* and select the JSON file, or drag the file into Postman.
- Configure variables in Postman before running:
  - `baseUrl` — default `http://localhost:8080`
  - `nodeId` — example `123`

Run examples:
- Use the `Get Node by ID` request (supports `maxDepth` query param).
- Use the `Post - Filter children transactions` request to POST a `TransactionFilter` JSON body.

Optional: run the collection via Newman (Postman CLI) after installing `newman`:

```bash
npm install -g newman
newman run transaction-graph-node-explorer.postman_collection.json
```

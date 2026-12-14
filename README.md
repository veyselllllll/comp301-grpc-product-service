# COMP301 – gRPC Product Service Lab

- **Student:** Veysel Taşdemir – 20232905003
- **Course / Assignment:** COMP301 Software Architectures – Building a gRPC-Based Product Service
- **Repository:** https://github.com/veyselllllll/comp301-grpc-product-service

## Prerequisites
- JDK 21
- Maven 3.9.x

## Build
```bash
mvn clean compile
```
Protobuf/gRPC classes are generated under `target/generated-sources/protobuf/` (not committed).

## Project structure
```
src/main/proto/product.proto                       Protobuf contract (messages + ProductService)
src/main/java/com/example/product/repository/      ProductRepository (in-memory, 9 products)
src/main/java/com/example/product/server/          ProductServiceImpl, ProductServer (localhost:9090)
src/main/java/com/example/product/client/          ProductClient (unary, NOT_FOUND, deadline, streaming)
src/main/java/com/example/product/demo/            SerializationDemo (Task 5.1)
```

## Run (two terminals)
Server (listens on **localhost:9090**):
```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```
Client:
```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```
Serialization demo (Task 5.1, no server needed):
```bash
mvn exec:java -Dexec.mainClass="com.example.product.demo.SerializationDemo"
```

## Deadline test (Task 4.3)
The client calls `GetAvailableProducts` with `withDeadlineAfter(2, TimeUnit.SECONDS)`.
The artificial delay is **disabled by default**. To test expiration, start the server with a 3 s delay:
```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer" -Dproduct.delay.ms=3000
```
Client output then shows:
```
Deadline exceeded! Server did not answer within 2 seconds -> DEADLINE_EXCEEDED
```

## Serialization output (Task 5.1)
```
Serialized bytes (hex): 08 96 01
Decoded productId: 150
Round-trip OK: true
```
`08` = field 1, wire type 0 (varint) → `(1 << 3) | 0`; `96 01` = 150 as varint.

## Schema evolution (Task 5.2)
`float rating = 7;` was added to `Product` using the next unused field number. Existing field numbers were not changed. Ratings are set in `ProductRepository` and printed by the client.

## Sample client output
```
=== Task 4.1: GetProduct (unary) ===
#1 Laptop Pro 14                            Electronics    42999.90 TL  available=true  rating=4.6
#4 Clean Code                               Books            650.00 TL  available=true  rating=4.7
#6 Coffee Maker                             Home            2499.00 TL  available=true  rating=4.1

=== Task 4.1 / 4.3: GetAvailableProducts (2s deadline) ===
#1 Laptop Pro 14 ... #2 Wireless Mouse ... #4 Clean Code ... #6 Coffee Maker ... #7 Desk Lamp ... #8 Leather Wallet

=== Task 4.2: Unknown product id (error handling) ===
OK, got NOT_FOUND: Product with id 999 not found

=== Task 4.4: StreamProducts (server streaming) ===
(available products arrive one by one, ~0.5 s apart)
Stream completed.
```

## Notes
- On Windows, the very first `mvn clean compile` can fail inside `protoc` while antivirus scans the freshly downloaded `protoc-gen-grpc-java` executable. Running the command again fixes it.
- In IntelliJ, after the first build use **Maven → Generate Sources and Update Folders** so generated classes are recognised.

## Incomplete features
None. All tasks (3.1–3.3, 4.1–4.4, 5.1–5.2) are implemented.

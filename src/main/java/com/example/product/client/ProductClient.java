package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * ProductService istemcisi: unary, hata yonetimi, deadline ve server streaming.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(HOST, PORT)
                .usePlaintext()          // TLS yok (lokal lab)
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub stub = ProductServiceGrpc.newBlockingStub(channel);

            // ---------- Task 4.1: Unary GetProduct ----------
            System.out.println("=== Task 4.1: GetProduct (unary) ===");
            for (int id : new int[]{1, 4, 6}) {
                Product p = stub.getProduct(ProductRequest.newBuilder().setProductId(id).build());
                print(p);
            }

            // ---------- Task 4.1 + 4.3: GetAvailableProducts with 2s deadline ----------
            System.out.println("\n=== Task 4.1 / 4.3: GetAvailableProducts (2s deadline) ===");
            try {
                ProductListResponse response = stub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getAvailableProducts(ProductListRequest.getDefaultInstance());
                response.getProductsList().forEach(ProductClient::print);
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("Deadline exceeded! Server did not answer within 2 seconds -> "
                            + e.getStatus().getCode());
                } else {
                    throw e;
                }
            }

            // ---------- Task 4.2: NOT_FOUND ----------
            System.out.println("\n=== Task 4.2: Unknown product id (error handling) ===");
            try {
                stub.getProduct(ProductRequest.newBuilder().setProductId(999).build());
                System.out.println("Unexpected: product 999 was found");
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("OK, got NOT_FOUND: " + e.getStatus().getDescription());
                } else {
                    System.out.println("Unexpected status: " + e.getStatus());
                }
            }

            // ---------- Task 4.4: Server streaming ----------
            System.out.println("\n=== Task 4.4: StreamProducts (server streaming) ===");
            Iterator<Product> stream = stub.streamProducts(ProductListRequest.getDefaultInstance());
            while (stream.hasNext()) {           // her urun gelir gelmez yazdirilir
                print(stream.next());
            }
            System.out.println("Stream completed.");

        } finally {
            // ---------- Kanali duzgun kapat ----------
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void print(Product p) {
        System.out.printf("#%d %-40s %-12s %10.2f TL  available=%-5s rating=%.1f%n",
                p.getProductId(), p.getName(), p.getCategory(), p.getPrice(), p.getAvailable(), p.getRating());
    }
}

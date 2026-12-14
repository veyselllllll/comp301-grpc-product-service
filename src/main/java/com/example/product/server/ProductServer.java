package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * gRPC sunucusunu localhost:9090 uzerinde baslatir.
 */
public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws IOException, InterruptedException {
        long delayMs = Long.getLong("product.delay.ms", 0L);

        Server server = ServerBuilder.forPort(PORT)
                .addService(new ProductServiceImpl(new ProductRepository(), delayMs))
                .build()
                .start();

        System.out.println("[server] ProductService started on localhost:" + PORT
                + (delayMs > 0 ? " (artificial delay " + delayMs + " ms ON)" : ""));

        // Ctrl+C ile kapatinca sunucuyu duzgun durdur
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("[server] Shutting down...");
            try {
                server.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                server.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));

        server.awaitTermination();
    }
}

package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;

/**
 * ProductService'in sunucu tarafi. Maven'in urettigi ProductServiceImplBase'i extend eder.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;

    /**
     * Task 4.3 icin yapay gecikme (ms). Normalde 0'dir.
     * Test icin sunucuyu -Dproduct.delay.ms=3000 ile baslat.
     */
    private final long artificialDelayMs;

    public ProductServiceImpl(ProductRepository repository) {
        this(repository, 0L);
    }

    public ProductServiceImpl(ProductRepository repository, long artificialDelayMs) {
        this.repository = repository;
        this.artificialDelayMs = artificialDelayMs;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        int id = request.getProductId();
        repository.findById(id).ifPresentOrElse(
                product -> {
                    responseObserver.onNext(product);
                    responseObserver.onCompleted();
                },
                () -> responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Product with id " + id + " not found")
                                .asRuntimeException())
        );
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        try {
            // Deadline testi icin "designated operation": sadece bu metotta gecikme var
            if (artificialDelayMs > 0) {
                System.out.println("[server] Simulating slow GetAvailableProducts: " + artificialDelayMs + " ms");
                Thread.sleep(artificialDelayMs);
            }
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(repository.findAvailable())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED.withDescription("Interrupted").asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> available = repository.findAvailable();
            for (Product product : available) {
                responseObserver.onNext(product);   // her urun ayri bir mesaj olarak gider
                Thread.sleep(500);                  // akisi gozle gorebilmek icin kucuk bekleme
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED.withDescription("Stream interrupted").asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }
}

package com.example.product.demo;

import com.example.product.ProductRequest;
import com.google.protobuf.InvalidProtocolBufferException;

/**
 * Task 5.1: ProductRequest'i byte dizisine cevirip (serialize) geri okuma (deserialize).
 */
public class SerializationDemo {

    public static void main(String[] args) throws InvalidProtocolBufferException {
        ProductRequest request = ProductRequest.newBuilder()
                .setProductId(150)
                .build();

        byte[] data = request.toByteArray();
        System.out.print("Serialized bytes (hex): ");
        for (byte value : data) {
            System.out.printf("%02X ", value & 0xFF);
        }
        System.out.println();

        ProductRequest decoded = ProductRequest.parseFrom(data);
        System.out.println("Decoded productId: " + decoded.getProductId());
        System.out.println("Round-trip OK: " + (decoded.getProductId() == 150));
    }
}

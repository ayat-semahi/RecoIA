package com.recoia.catalog_service.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class GrpcServerRunner implements CommandLineRunner {

    private final CatalogGrpcService service;
    private Server server;

    public GrpcServerRunner(CatalogGrpcService service) { this.service = service; }

    @Override
    public void run(String... args) throws Exception {
        server = ServerBuilder.forPort(9090).addService(service).build().start();
    }

    @PreDestroy
    public void stop() { if (server != null) server.shutdown(); }
}
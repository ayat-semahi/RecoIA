package com.recoia.catalog_service.grpc;

import org.springframework.stereotype.Component;

import com.recoia.catalog_service.repository.BookRepository;
import com.recoia.grpc.BookMsg;
import com.recoia.grpc.BooksReply;
import com.recoia.grpc.BooksRequest;
import com.recoia.grpc.CatalogGrpcGrpc;

import io.grpc.stub.StreamObserver;

@Component
public class CatalogGrpcService extends CatalogGrpcGrpc.CatalogGrpcImplBase {

    private final BookRepository repo;

    public CatalogGrpcService(BookRepository repo) { this.repo = repo; }

    @Override
    public void getBooks(BooksRequest req, StreamObserver<BooksReply> out) {
        BooksReply.Builder reply = BooksReply.newBuilder();
        repo.findAll().forEach(b -> reply.addBooks(BookMsg.newBuilder()
                .setId(b.getId())
                .setTitre(nz(b.getTitre()))
                .setAuteur(nz(b.getAuteur()))
                .setGenre(nz(b.getGenre()))
                .setDescription(nz(b.getDescription()))
                .setImageUrl(nz(b.getImageUrl()))
                .build()));
        out.onNext(reply.build());
        out.onCompleted();
    }

    private String nz(String s) { return s == null ? "" : s; }
}
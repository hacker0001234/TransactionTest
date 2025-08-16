package com.example.TransactionTest;

import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.IsolationLevel;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class MainService {
    private final DatabaseClient databaseClient;
    private final ConnectionFactory connectionFactory;

    public MainService(DatabaseClient databaseClient, ConnectionFactory connectionFactory) {
        this.databaseClient = databaseClient;
        this.connectionFactory = connectionFactory;
    }

    public Mono<MainDTO> getMainDTO(Long id) {
     String sql = "SELECT * FROM transactiontest WHERE id = ?";

     return databaseClient.sql(sql)
             .bind(0, id)
             .map(row -> {
                 MainDTO mainDTO = new MainDTO();
                    mainDTO.setId(row.get("id", Long.class));
                    mainDTO.setBalance(row.get("balance", Integer.class));
                    return mainDTO;
             }).one();
    }

    public Mono<Void> postMainDTO(int balance) {
        String sql = "INSERT INTO transactiontest (balance) VALUES (:balance)";

        return databaseClient.sql(sql)
                .bind("balance", balance)
                .then();
    }

    public Mono<String> tryTransaction(TransactionDTO transactionDTO) {

        String sqlGetTransferBalance = "SELECT balance FROM transactiontest WHERE id = ? FOR UPDATE;";
        String sqlGetReceiverBalance = "SELECT balance FROM transactiontest WHERE id = ? FOR UPDATE;";
        String sqlReceiverSetBalance = "UPDATE transactiontest SET balance = balance + ? WHERE id = ?;";
        String sqlTransferSetBalance = "UPDATE transactiontest SET balance = balance - ? WHERE id = ?";

       return Mono.from(connectionFactory.create())
               .flatMap(connection ->
                       Mono.from(connection.setTransactionIsolationLevel(IsolationLevel.SERIALIZABLE))
                                       .then(Mono.from(connection.beginTransaction())
                                               .then(Mono.from(connection.createStatement(
                                                       sqlGetTransferBalance)
                                                       .bind(0, transactionDTO.getTransferId())
                                                       .execute())
                                                       .flatMap(result -> Mono.from(result.getRowsUpdated()))
                                               )
                                               .then(Mono.from(connection.createStatement(
                                                       sqlGetReceiverBalance)
                                                       .bind(0, transactionDTO.getReceiverId())
                                                       .execute())
                                                       .flatMap(result -> Mono.from(result.getRowsUpdated()))
                                               )
                                               .then(Mono.from(connection.createStatement(
                                                       sqlReceiverSetBalance)
                                                       .bind(0, transactionDTO.getAmount())
                                                       .bind(1, transactionDTO.getReceiverId())
                                                       .execute())
                                                       .flatMap(result -> Mono.from(result.getRowsUpdated()))
                                                       .flatMap(rowsUpdated -> {
                                                           if (rowsUpdated == 0) {
                                                               return Mono.error(new RuntimeException("Receiver not found or insufficient balance"));
                                                           }
                                                           return Mono.just(rowsUpdated);
                                                       })
                                               )
                                               .then(Mono.from(connection.createStatement(
                                                        sqlTransferSetBalance)
                                                       .bind(0,transactionDTO.getAmount())
                                                       .bind(1,transactionDTO.getTransferId())
                                                       .execute())
                                                       .flatMap(result -> Mono.from(result.getRowsUpdated()))
                                                       .flatMap(rowsUpdated -> {
                                                           if (rowsUpdated == 0) {
                                                               return Mono.error(new RuntimeException("Transfer not found or insufficient balance"));
                                                           }
                                                           return Mono.just(rowsUpdated);
                                                       })
                                               )
                                               .then(Mono.from(connection.commitTransaction()))
                                               .then(Mono.just("success"))
                                               .onErrorResume(e -> Mono.from(connection.rollbackTransaction())
                                                       .then(Mono.just("error"))
                                               .publishOn(Schedulers.boundedElastic())
                                               .doFinally(s -> Mono.from(connection.close()).subscribe()))
               ));
    }
}

package com.example.TransactionTest;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
public class MainController {

    private final MainService mainService;

    public MainController(MainService mainService) {
        this.mainService = mainService;
    }

    @GetMapping("/testGet")
    public Mono<MainDTO> getMainDTO(@RequestParam String id) {
        return mainService.getMainDTO(Long.parseLong(id));
    }

    @PostMapping("/testPost")
    public Mono<Void> postMainDTO(@RequestBody Map<String, Object> requestBody) {
        return mainService.postMainDTO(Integer.parseInt(requestBody.get("balance").toString()));
    }

    @PostMapping("/testTransaction")
    public Mono<String> tryTransaction(@RequestBody TransactionDTO transactionDTO) {
        return mainService.tryTransaction(transactionDTO);
    }
}

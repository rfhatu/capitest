package com.capitec.fraud.controller;

import com.capitec.fraud.dto.TransactionEventRequest;
import com.capitec.fraud.dto.TransactionEventResponse;
import com.capitec.fraud.service.FraudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final FraudService fraudService;

    public EventController(FraudService fraudService) { this.fraudService = fraudService; }

    @PostMapping
    public ResponseEntity<TransactionEventResponse> postEvent(@Valid @RequestBody TransactionEventRequest req){
        var result = fraudService.processEvent(req);
        var resp = new TransactionEventResponse(result.txId(), result.flagged(), result.score(), result.summary());
        return new ResponseEntity<>(resp, result.flagged() ? HttpStatus.ACCEPTED : HttpStatus.CREATED);
    }
}

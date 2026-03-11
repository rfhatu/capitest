package com.capitec.fraud.integration;

import com.capitec.fraud.dto.TransactionEventRequest;
import com.capitec.fraud.domain.TxChannel;
import com.capitec.fraud.service.FraudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class FraudServiceIntegrationTest {

    @Autowired
    FraudService service;

   // @Test
    void processSimpleEvent(){
        var req = new TransactionEventRequest(
                "ext-1","acc-1","m1","GROCERY", new BigDecimal("1000"),"ZAR", Instant.now(),"ZA", TxChannel.ECOM, "d1", null, null
        );
        var result = service.processEvent(req);
        assertNotNull(result.txId());
    }
}

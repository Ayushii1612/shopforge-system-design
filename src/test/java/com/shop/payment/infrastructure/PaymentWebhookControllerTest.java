package com.shop.payment.infrastructure;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shop.payment.application.PaymentWebhookService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PaymentWebhookControllerTest {

    @Test
    void acceptsRetriedWebhookAndDelegatesOnce() throws Exception {
        PaymentWebhookService service = Mockito.mock(PaymentWebhookService.class);
        when(service.process("evt-123", "order-123", "AUTHORIZED", "signature-valid"))
                .thenReturn(false);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new PaymentWebhookController(service))
                .build();

        mockMvc.perform(post("/api/v1/payments/webhook")
                        .header("X-Payment-Signature", "signature-valid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"evt-123\",\"orderId\":\"order-123\",\"status\":\"AUTHORIZED\"}"))
                .andExpect(status().isOk());

        verify(service).process("evt-123", "order-123", "AUTHORIZED", "signature-valid");
    }
}

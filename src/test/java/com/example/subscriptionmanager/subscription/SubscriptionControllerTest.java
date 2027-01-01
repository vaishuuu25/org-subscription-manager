package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.security.JwtUtil;
import com.example.subscriptionmanager.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SubscriptionControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtUtil jwtUtil;

    @MockitoBean
    SubscriptionService subscriptionService;

    private static final String VALID_JSON = """
        {
          "vendor": "Slack",
          "planName": "Business+",
          "cost": 1250.00,
          "billingCycle": "MONTHLY",
          "startDate": "2027-01-01",
          "renewalDate": "2027-02-01",
          "noticePeriodDays": 30,
          "autoRenew": true
        }
        """;

    private static final String INVALID_JSON = """
        {
          "vendor": "",
          "planName": "Business+",
          "cost": 1250.00,
          "billingCycle": "MONTHLY",
          "startDate": "2027-01-01",
          "renewalDate": "2027-02-01",
          "noticePeriodDays": -1,
          "autoRenew": true
        }
        """;
    @Test
    void createSubscription_whenBodyIsValid_returns201AndPassesCallersValues() throws Exception {
        String token= jwtUtil.generateToken(5L,9L, Role.ADMIN);

        mockMvc.perform(MockMvcRequestBuilders.post("/subscriptions").content(VALID_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization","Bearer "+token))
                .andExpect(status().isCreated());

        verify(subscriptionService).createSubscription(any(CreateSubscriptionRequest.class),eq(5L),eq(9L),eq(Role.ADMIN));

    }

    @Test
    void createSubscription_whenBodyIsInvalid_returns400AndServiceNotCalled() throws Exception {
        String token= jwtUtil.generateToken(5L,9L, Role.ADMIN);

        mockMvc.perform(MockMvcRequestBuilders.post("/subscriptions").content(INVALID_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(subscriptionService);
    }

    @Test
    void createSubscription_whenNoToken_returns401() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/subscriptions").content(VALID_JSON)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication required"));

        verifyNoInteractions(subscriptionService);
    }

    @Test
    void getSubscriptions_withValidToken_returns200AndThePage() throws Exception {
        String token = jwtUtil.generateToken(5L, 9L, Role.ADMIN);

        when(subscriptionService.listSubscriptions(9L, 1, 20))
                .thenReturn(new PageResponse<>(List.of(), 1, 20, 0, 0));

        mockMvc.perform(MockMvcRequestBuilders.get("/subscriptions?page=1&size=20")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNo").value(1))
                .andExpect(jsonPath("$.size").value(20));

        verify(subscriptionService).listSubscriptions(9L, 1, 20);
    }
}

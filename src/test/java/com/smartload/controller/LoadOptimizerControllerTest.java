package com.smartload.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class LoadOptimizerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200() throws Exception {

        String requestJson = """
{
  "truck": {
    "id": "T1",
    "maxWeightLbs": 1000,
    "maxVolumeCuft": 1000
  },
  "orders": [
    {
      "id": "O1",
      "origin": "NY",
      "destination": "NJ",
      "weightLbs": 100,
      "volumeCuft": 50,
      "payoutCents": 5000,
      "pickupDate": "2025-12-01",
      "deliveryDate": "2025-12-02",
      "hazmat": false
    }
  ]
}
""";

        mockMvc.perform(post("/api/v1/load-optimizer/optimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn413() throws Exception {
        StringBuilder orders = new StringBuilder("[");

        for (int i = 0; i < 23; i++) {
            orders.append("""
        {
          "id": "o%s",
          "payoutCents": 1000,
          "weightLbs": 100,
          "volumeCuft": 100,
          "origin": "LA",
          "destination": "TX",
          "pickupDate": "2025-12-01",
          "deliveryDate": "2025-12-02",
          "hazmat": false
        },""".formatted(i));
        }

        orders.deleteCharAt(orders.length()-1);
        orders.append("]");

        String json = """
        {
          "truck": {
            "id": "t1",
            "maxWeightLbs": 44000,
            "maxVolumeCuft": 3000
          },
          "orders": %s
        }
        """.formatted(orders.toString());

        mockMvc.perform(post("/api/v1/load-optimizer/optimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isPayloadTooLarge());
    }
}

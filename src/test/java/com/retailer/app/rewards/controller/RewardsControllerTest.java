package com.retailer.app.rewards.controller;

import com.retailer.app.rewards.dto.CustomerRewardsResponse;
import com.retailer.app.rewards.dto.MonthlyRewards;
import com.retailer.app.rewards.exception.CustomerNotFoundException;
import com.retailer.app.rewards.exception.GlobalExceptionHandler;
import com.retailer.app.rewards.service.RewardsService;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RewardsController.class)
@Import(GlobalExceptionHandler.class)
class RewardsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RewardsService rewardsService;

    @Test
    void getAllRewards_returnsListOfCustomers() throws Exception {
        var rewards = new CustomerRewardsResponse(1L, "Alice", List.of(
                new MonthlyRewards(YearMonth.of(2026, 1), 90)
        ), 90);

        when(rewardsService.calculateRewardsForAllCustomers()).thenReturn(List.of(rewards));

        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerId", is(1)))
                .andExpect(jsonPath("$[0].customerName", is("Alice")))
                .andExpect(jsonPath("$[0].totalPoints", is(90)));
    }

    @Test
    void getRewardsByCustomerId_returnsMonthlyBreakdown() throws Exception {
        var rewards = new CustomerRewardsResponse(1L, "Alice", List.of(
                new MonthlyRewards(YearMonth.of(2026, 1), 90),
                new MonthlyRewards(YearMonth.of(2026, 2), 250)
        ), 340);

        when(rewardsService.calculateRewardsForCustomer(1L)).thenReturn(rewards);

        mockMvc.perform(get("/api/rewards/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName", is("Alice")))
                .andExpect(jsonPath("$.monthlyRewards", hasSize(2)))
                .andExpect(jsonPath("$.monthlyRewards[0].month", is("2026-01")))
                .andExpect(jsonPath("$.monthlyRewards[0].points", is(90)))
                .andExpect(jsonPath("$.totalPoints", is(340)));
    }

    @Test
    void getRewardsByCustomerId_unknownId_returns404() throws Exception {
        when(rewardsService.calculateRewardsForCustomer(9999L))
                .thenThrow(new CustomerNotFoundException(9999L));

        mockMvc.perform(get("/api/rewards/9999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("9999")));
    }

    @Test
    void getRewardsByCustomerId_invalidIdFormat_returns400() throws Exception {
        mockMvc.perform(get("/api/rewards/abc").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllRewards_emptyList_returnsEmptyArray() throws Exception {
        when(rewardsService.calculateRewardsForAllCustomers()).thenReturn(List.of());

        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}

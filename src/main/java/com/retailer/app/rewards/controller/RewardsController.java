package com.retailer.app.rewards.controller;

import com.retailer.app.rewards.dto.CreateCustomerRequest;
import com.retailer.app.rewards.dto.CustomerResponse;
import com.retailer.app.rewards.dto.CustomerRewardsResponse;
import com.retailer.app.rewards.service.RewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Customer reward points based on purchase transactions")
public class RewardsController {

    private final RewardsService rewardsService;

    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    @GetMapping
    @Operation(summary = "Get reward points for all customers",
               description = "Returns monthly breakdown and total points for every customer")
    public ResponseEntity<List<CustomerRewardsResponse>> getAllRewards() {
        return ResponseEntity.ok(rewardsService.calculateRewardsForAllCustomers());
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get reward points for a specific customer",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Rewards found"),
                   @ApiResponse(responseCode = "404", description = "Customer not found")
               })
    public ResponseEntity<CustomerRewardsResponse> getRewardsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(rewardsService.calculateRewardsForCustomer(customerId));
    }

    // REST concepts demonstrated by this endpoint:
    //   - Resource-oriented URI (plural noun: /customers), not a verb (/createCustomer)
    //   - POST for creation: non-idempotent, server-assigned identifier (contrast: PUT is idempotent)
    //   - Content negotiation via consumes/produces (server contract is explicit)
    //   - Request body bound to a DTO, NOT the JPA entity (decouple wire format from persistence)
    //   - Bean Validation via @Valid + constraints on the DTO; failures become 400 + ProblemDetail
    //   - 201 Created with a Location header pointing at the new resource (RFC 7231)
    //   - Response body returns the canonical representation of what was created
    //   - 409 Conflict for duplicate-name business rule, via a domain exception + @RestControllerAdvice
    //   - Errors use ProblemDetail (RFC 7807) for a standard machine-readable error format
    //   - OpenAPI annotations document each response code
    @PostMapping(value = "/customers",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new customer",
               description = "Registers a new customer in the rewards system",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Customer created"),
                   @ApiResponse(responseCode = "400", description = "Validation failed"),
                   @ApiResponse(responseCode = "409", description = "Customer with that name already exists")
               })
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        CustomerResponse created = rewardsService.createCustomer(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .replacePath("/api/rewards/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}

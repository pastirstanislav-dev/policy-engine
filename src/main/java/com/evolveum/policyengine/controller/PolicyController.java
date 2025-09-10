package com.evolveum.policyengine.controller;

import com.evolveum.policyengine.model.Policy;
import com.evolveum.policyengine.service.PolicyService;
import com.evolveum.policyengine.service.PolicyEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * A REST controller for managing policies.
 * This class exposes a set of RESTful endpoints for performing CRUD operations on policies,
 * and it triggers a policy recomputation for all users whenever a policy is created, updated, or deleted.
 */
@RestController
@RequestMapping("/api/policies")
@Tag(name = "Policy Management", description = "Operations related to policy management")
public class PolicyController {

    private final PolicyService policyService;
    private final PolicyEngineService policyEngineService;

    /**
     * Constructs a new PolicyController.
     *
     * @param policyService The service for managing policy data.
     * @param policyEngineService The service for recomputing policies for users.
     */
    public PolicyController(PolicyService policyService, PolicyEngineService policyEngineService) {
        this.policyService = policyService;
        this.policyEngineService = policyEngineService;
    }

    /**
     * Retrieves all policies.
     *
     * @return A collection of all policy objects.
     */
    @GetMapping
    @Operation(summary = "Get a list of all policies")
    public Collection<Policy> getAllPolicies() {
        return policyService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a policy by its unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy found successfully"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    public ResponseEntity<Policy> getPolicyById(@PathVariable String id) {
        return policyService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new policy and recompute policies for all users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy created successfully")
    })
    public ResponseEntity<Policy> createPolicy(@Valid @RequestBody Policy policy) {
        Policy createdPolicy = policyService.save(policy);
        policyEngineService.recomputeAllUsersPolicies();
        return ResponseEntity.ok(createdPolicy);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing policy by ID and recompute policies for all users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy updated successfully"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    public ResponseEntity<Policy> updatePolicy(@Valid @PathVariable String id, @RequestBody Policy policy) {
        if (policyService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        policy.setId(id);
        Policy updatedPolicy = policyService.save(policy);
        policyEngineService.recomputeAllUsersPolicies();
        return ResponseEntity.ok(updatedPolicy);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a policy by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Policy deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    public ResponseEntity<Void> deletePolicy(@PathVariable String id) {
        if (policyService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        policyService.deleteById(id);
        policyEngineService.recomputeAllUsersPolicies();
        return ResponseEntity.noContent().build();
    }
}

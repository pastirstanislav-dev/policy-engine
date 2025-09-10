package com.evolveum.policyengine.controller;

import com.evolveum.policyengine.model.Policy;
import com.evolveum.policyengine.service.PolicyService;
import com.evolveum.policyengine.service.PolicyEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class PolicyControllerTest {

    @Mock
    private PolicyService policyService;

    @Mock
    private PolicyEngineService policyEngineService;

    @InjectMocks
    private PolicyController policyController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- Tests for GET /api/policies ---
    @Test
    void testGetAllPolicies() {
        Policy policy1 = new Policy();
        Policy policy2 = new Policy();
        when(policyService.findAll()).thenReturn(List.of(policy1, policy2));

        Collection<Policy> result = policyController.getAllPolicies();

        assertEquals(2, result.size());
        assertTrue(result.contains(policy1));
        assertTrue(result.contains(policy2));
    }

    // --- Tests for GET /api/policies/{id} ---
    @Test
    void testGetPolicyById_Found() {
        Policy policy = new Policy();
        policy.setId("1");
        when(policyService.findById("1")).thenReturn(Optional.of(policy));

        ResponseEntity<Policy> response = policyController.getPolicyById("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(policy, response.getBody());
    }

    @Test
    void testGetPolicyById_NotFound() {
        when(policyService.findById("2")).thenReturn(Optional.empty());

        ResponseEntity<Policy> response = policyController.getPolicyById("2");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.hasBody());
    }

    // --- Tests for POST /api/policies ---
    @Test
    void testCreatePolicy() {
        Policy newPolicy = new Policy();
        newPolicy.setId("new-policy");
        when(policyService.save(any(Policy.class))).thenReturn(newPolicy);

        ResponseEntity<Policy> response = policyController.createPolicy(newPolicy);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(newPolicy, response.getBody());
        verify(policyEngineService, times(1)).recomputeAllUsersPolicies();
    }

    // --- Tests for PUT /api/policies/{id} ---
    @Test
    void testUpdatePolicy_Found() {
        Policy existingPolicy = new Policy();
        existingPolicy.setId("existing-policy");
        when(policyService.findById("existing-policy")).thenReturn(Optional.of(existingPolicy));
        when(policyService.save(any(Policy.class))).thenReturn(existingPolicy);

        ResponseEntity<Policy> response = policyController.updatePolicy("existing-policy", existingPolicy);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(existingPolicy, response.getBody());
        verify(policyEngineService, times(1)).recomputeAllUsersPolicies();
    }

    @Test
    void testUpdatePolicy_NotFound() {
        Policy nonExistentPolicy = new Policy();
        when(policyService.findById("non-existent")).thenReturn(Optional.empty());

        ResponseEntity<Policy> response = policyController.updatePolicy("non-existent", nonExistentPolicy);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.hasBody());
        verify(policyEngineService, never()).recomputeAllUsersPolicies();
    }

    // --- Tests for DELETE /api/policies/{id} ---
    @Test
    void testDeletePolicy_Found() {
        when(policyService.findById("1")).thenReturn(Optional.of(new Policy()));

        ResponseEntity<Void> response = policyController.deletePolicy("1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(policyService, times(1)).deleteById("1");
        verify(policyEngineService, times(1)).recomputeAllUsersPolicies();
    }

    @Test
    void testDeletePolicy_NotFound() {
        when(policyService.findById("2")).thenReturn(Optional.empty());

        ResponseEntity<Void> response = policyController.deletePolicy("2");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(policyService, never()).deleteById(anyString());
        verify(policyEngineService, never()).recomputeAllUsersPolicies();
    }
}
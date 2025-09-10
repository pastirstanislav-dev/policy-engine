package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.Policy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolicyServiceTest {

    private PolicyService policyService;

    @BeforeEach
    void setUp() {
        policyService = new PolicyService();
    }

    @Test
    void testSaveAndFindPolicy() {
        Policy policy = new Policy();
        policy.setId("test-policy");
        policy.setName("Test Policy");
        policyService.save(policy);

        Optional<Policy> foundPolicy = policyService.findById("test-policy");
        assertTrue(foundPolicy.isPresent());
        assertEquals("Test Policy", foundPolicy.get().getName());
    }

    @Test
    void testFindAllPolicies() {
        Policy policy1 = new Policy();
        policy1.setId("test-policy1");
        policy1.setName("Test Policy 1");
        policyService.save(policy1);
        Policy policy2 = new Policy();
        policy2.setId("test-policy2");
        policy2.setName("Test Policy 2");
        policyService.save(policy2);

        policyService.save(policy1);
        policyService.save(policy2);
        assertEquals(2, policyService.findAll().size());
    }


    @Test
    void testDeleteById() {
        Policy policy = new Policy();
        policy.setId("test-policy-1");
        policy.setName("Test Policy 1");

        policyService.save(policy);

        assertTrue(policyService.findById("test-policy-1").isPresent());

        policyService.deleteById("test-policy-1");

        assertTrue(policyService.findById("test-policy-1").isEmpty());
    }

}

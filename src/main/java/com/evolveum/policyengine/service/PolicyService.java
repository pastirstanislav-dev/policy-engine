package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.Policy;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A service class for managing policies within the application.
 * This service provides basic CRUD (Create, Read, Update, Delete) operations
 * for policy objects, using an in-memory map for data storage.
 * <p>
 * In a production environment, this would typically be replaced by a
 * database-backed repository.
 */
@Service
public class PolicyService {

    private final Map<String, Policy> policies = new HashMap<>();

    /**
     * Retrieves all policies currently stored in the system.
     *
     * @return A collection of all policy objects.
     */
    public Collection<Policy> findAll() {
        return policies.values();
    }

    /**
     * Finds a policy by its unique identifier.
     *
     * @param id The unique ID of the policy to find.
     * @return An {@link Optional} containing the policy if found, or an empty Optional otherwise.
     */
    public Optional<Policy> findById(String id) {
        return Optional.ofNullable(policies.get(id));
    }

    /**
     * Saves a policy to the system.
     * If a policy with the same ID already exists, it will be updated.
     *
     * @param policy The policy object to be saved.
     * @return The saved policy object.
     */
    public Policy save(Policy policy) {
        policies.put(policy.getId(), policy);
        return policy;
    }

    /**
     * Deletes a policy from the system by its unique ID.
     *
     * @param id The unique ID of the policy to be deleted.
     */
    public void deleteById(String id) {
        policies.remove(id);
    }
}

package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.User;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A service class for managing user entities.
 * This service provides basic CRUD (Create, Read, Update, Delete) operations for user objects,
 * utilizing an in-memory map for data storage.
 * <p>
 * In a production environment, this would typically be replaced by a
 * database-backed repository for persistent storage.
 */
@Service
public class UserService {

    private final Map<String, User> users = new HashMap<>();

    /**
     * Retrieves all users currently stored in the system.
     *
     * @return A collection of all user objects.
     */
    public Collection<User> findAll() {
        return users.values();
    }

    /**
     * Finds a user by their unique name (ID).
     *
     * @param name The unique name of the user to find.
     * @return An {@link Optional} containing the user if found, or an empty Optional otherwise.
     */
    public Optional<User> findById(String name) {
        return Optional.ofNullable(users.get(name));
    }

    /**
     * Saves a user to the system.
     * If a user with the same name already exists, it will be updated.
     *
     * @param user The user object to be saved. The user's name is used as the unique key.
     * @return The saved user object.
     */
    public User save(User user) {
        users.put(user.getName(), user);
        return user;
    }

    /**
     * Deletes a user from the system by their unique name.
     *
     * @param name The unique name of the user to be deleted.
     */
    public void deleteById(String name) {
        users.remove(name);
    }
}

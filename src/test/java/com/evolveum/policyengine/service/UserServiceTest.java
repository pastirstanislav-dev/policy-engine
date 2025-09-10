package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void testSaveAndFindUser() {
        User user = new User();
        user.setName("jdoe");
        user.setFirstName("John");
        userService.save(user);

        Optional<User> foundUser = userService.findById("jdoe");
        assertTrue(foundUser.isPresent());
        assertEquals("John", foundUser.get().getFirstName());
    }

    @Test
    void testFindAllUsers() {
        User user1 = new User();
        user1.setName("jdoe");
        user1.setFirstName("John");
        userService.save(user1);

        User user2 = new User();
        user2.setName("jdoe2");
        user2.setFirstName("John");
        userService.save(user2);
        assertEquals(2, userService.findAll().size());
    }

    @Test
    void testDeleteById() {
        User user = new User();
        user.setName("jdoe");
        userService.save(user);

        assertTrue(userService.findById("jdoe").isPresent());

        userService.deleteById("jdoe");

        assertTrue(userService.findById("jdoe").isEmpty());
    }
}

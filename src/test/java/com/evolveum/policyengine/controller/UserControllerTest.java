package com.evolveum.policyengine.controller;

import com.evolveum.policyengine.model.User;
import com.evolveum.policyengine.service.PolicyEngineService;
import com.evolveum.policyengine.service.UserService;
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

class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private PolicyEngineService policyEngineService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- Tests for GET /api/users ---
    @Test
    void testGetAllUsers() {
        User user1 = new User();
        user1.setName("johndoe");
        User user2 = new User();
        user2.setName("janedoe");
        when(userService.findAll()).thenReturn(List.of(user1, user2));

        Collection<User> result = userController.getAllUsers();

        assertEquals(2, result.size());
        assertTrue(result.contains(user1));
        assertTrue(result.contains(user2));
    }

    // --- Tests for GET /api/users/{name} ---
    @Test
    void testGetUserByName_Found() {
        User user = new User();
        user.setName("johndoe");
        when(userService.findById("johndoe")).thenReturn(Optional.of(user));

        ResponseEntity<User> response = userController.getUserByName("johndoe");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(user, response.getBody());
    }

    @Test
    void testGetUserByName_NotFound() {
        when(userService.findById("nonexistent")).thenReturn(Optional.empty());

        ResponseEntity<User> response = userController.getUserByName("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.hasBody());
    }

    // --- Tests for POST /api/users ---
    @Test
    void testCreateUser() {
        User newUser = new User();
        newUser.setName("newuser");
        when(userService.save(any(User.class))).thenReturn(newUser);

        ResponseEntity<User> response = userController.createUser(newUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(newUser, response.getBody());
        verify(policyEngineService, times(1)).recomputePoliciesForUser("newuser");
    }

    // --- Tests for PUT /api/users/{name} ---
    @Test
    void testUpdateUser_Found() {
        User existingUser = new User();
        existingUser.setName("existinguser");
        when(userService.findById("existinguser")).thenReturn(Optional.of(existingUser));
        when(userService.save(any(User.class))).thenReturn(existingUser);

        ResponseEntity<User> response = userController.updateUser("existinguser", existingUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(existingUser, response.getBody());
        verify(policyEngineService, times(1)).recomputePoliciesForUser("existinguser");
    }

    @Test
    void testUpdateUser_NotFound() {
        User nonExistentUser = new User();
        when(userService.findById("nonexistent")).thenReturn(Optional.empty());

        ResponseEntity<User> response = userController.updateUser("nonexistent", nonExistentUser);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.hasBody());
        verify(policyEngineService, never()).recomputePoliciesForUser(anyString());
    }

    // --- Tests for DELETE /api/users/{name} ---
    @Test
    void testDeleteUser_Found() {
        when(userService.findById("userToDelete")).thenReturn(Optional.of(new User()));

        ResponseEntity<Void> response = userController.deleteUser("userToDelete");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(userService, times(1)).deleteById("userToDelete");
        verify(policyEngineService, never()).recomputePoliciesForUser(anyString());
    }

    @Test
    void testDeleteUser_NotFound() {
        when(userService.findById("nonexistent")).thenReturn(Optional.empty());

        ResponseEntity<Void> response = userController.deleteUser("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(userService, never()).deleteById(anyString());
    }
}

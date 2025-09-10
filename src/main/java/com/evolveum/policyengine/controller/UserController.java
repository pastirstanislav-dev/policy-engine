package com.evolveum.policyengine.controller;

import com.evolveum.policyengine.model.User;
import com.evolveum.policyengine.service.UserService;
import com.evolveum.policyengine.service.PolicyEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Operations related to user management")
public class UserController {

    private final UserService userService;
    private final PolicyEngineService policyEngineService;

    public UserController(UserService userService, PolicyEngineService policyEngineService) {
        this.userService = userService;
        this.policyEngineService = policyEngineService;
    }

    @GetMapping
    @Operation(summary = "Get a list of all users")
    public Collection<User> getAllUsers() {
        return userService.findAll();
    }

    @GetMapping("/{name}")
    @Operation(summary = "Get a user by their unique name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<User> getUserByName(@PathVariable String name) {
        return userService.findById(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user data provided")
    })
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        User createdUser = userService.save(user);
        policyEngineService.recomputePoliciesForUser(createdUser.getName());
        return ResponseEntity.ok(createdUser);
    }

    @PutMapping("/{name}")
    @Operation(summary = "Update an existing user by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<User> updateUser(@Valid @PathVariable String name, @RequestBody User user) {
        if (userService.findById(name).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        user.setName(name);
        User updatedUser = userService.save(user);
        policyEngineService.recomputePoliciesForUser(updatedUser.getName());
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{name}")
    @Operation(summary = "Delete a user by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable String name) {
        if (userService.findById(name).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        userService.deleteById(name);
        return ResponseEntity.noContent().build();
    }
}

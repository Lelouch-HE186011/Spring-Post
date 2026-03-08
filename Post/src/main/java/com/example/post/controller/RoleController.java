package com.example.post.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.post.helper.ApiResponse;
import com.example.post.model.Role;
import com.example.post.service.RoleService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<Role>> createrole(@Valid @RequestBody Role inputRole) {
        Role roleInDB = this.roleService.createRole(inputRole);
        return ApiResponse.created(roleInDB);
    }

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<Role>>> getAllRoles() {
        List<Role> roles = this.roleService.fetchRoles();
        return ApiResponse.success(roles);
    }

    @GetMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<Role>> getRoleById(@PathVariable Long id) {
        Role role = this.roleService.findRoleById(id);
        return ApiResponse.success(role);
    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<String>> updateRoleById(@PathVariable Long id, @RequestBody Role updateRole) {
        updateRole.setId(id);
        this.roleService.updateRole(updateRole);
        return ApiResponse.success("update role successfully");
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<String>> updateroleById(@PathVariable Long id) {
        this.roleService.deleteRoleById(id);
        return ApiResponse.success("delete role successfully");
    }
}

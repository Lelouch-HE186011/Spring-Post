package com.example.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.post.helper.exception.ResourceAlreadyExistsException;
import com.example.post.helper.exception.ResourceNotFoundException;
import com.example.post.model.Role;
import com.example.post.repository.RoleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    public List<Role> fetchRoles() {
        List<Role> userRole = this.roleRepository.findAll();
        return userRole;
    }

    public Role createRole(Role role) {
        // save user to database
        // orm
        if(this.roleRepository.existsByName(role.getName())) {
            throw new ResourceAlreadyExistsException("Role already exists with name: " + role.getName());
        }
        return this.roleRepository.save(role);
    }

    public Role findRoleById(Long id) {
        return this.roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
    }

    public Role updateRole(Role role) {
        Role currentRoleInDB = this.findRoleById(role.getId());
        if (currentRoleInDB != null) {
            if(this.roleRepository.existsByName(role.getName()) && !currentRoleInDB.getName().equals(role.getName())) {
                throw new ResourceAlreadyExistsException("Role already exists with name: " + role.getName());
            }
            currentRoleInDB.setName(role.getName());
            return this.roleRepository.save(currentRoleInDB);
        }
        return null;
    }

    public void deleteRoleById(Long id) {
        this.roleRepository.deleteById(id);
    }
}

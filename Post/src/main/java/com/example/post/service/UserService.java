/*
 * Author: Hỏi Dân IT - @hoidanit 
 *
 * This source code is developed for the course
 * "Java Spring Siêu Tốc - Tự Học Java Spring Từ Số 0 Dành Cho Beginners từ A tới Z".
 * It is intended for educational purposes only.
 * Unauthorized distribution, reproduction, or modification is strictly prohibited.
 *
 * Copyright (c) 2025 Hỏi Dân IT. All Rights Reserved.
 */

package com.example.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.post.helper.exception.ResourceAlreadyExistsException;
import com.example.post.helper.exception.ResourceNotFoundException;
import com.example.post.model.Role;
import com.example.post.model.User;
import com.example.post.model.dto.RoleResponseDTO;
import com.example.post.model.dto.UserRequestDTO;
import com.example.post.model.dto.UserResponseDTO;
import com.example.post.repository.RoleRepository;
import com.example.post.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

	public List<UserResponseDTO> fetchUsers() {
		// Logic fetch user/kết nối DB thực tế sẽ ở đây

		List<UserResponseDTO> userList = this.userRepository.findAll().stream().map(
                user -> UserResponseDTO.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .address(user.getAddress())
                        .role(new RoleResponseDTO(user.getRole().getId(), user.getRole().getName()))
                        .build()
        ).collect(Collectors.toList());
		// select * from users

		return userList;
	}

    public UserResponseDTO convertUserToDTO(User user) {
        RoleResponseDTO userRole = new RoleResponseDTO(user.getRole().getId(), user.getRole().getName());
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .address(user.getAddress())
                .role(userRole)
                .build();
    }

	public UserResponseDTO createUser(User user) {
		// save user to database
		// orm
        if(this.userRepository.existsByEmail(user.getEmail())) {
            throw new ResourceAlreadyExistsException("Email đã tồn tại");
        }

        //check role
        Long roleId = user.getRole().getId();
        String roleName = user.getRole().getName();
        Role roleInDB = this.roleRepository.findByIdOrName(roleId, roleName).orElseThrow(() -> new ResourceNotFoundException("Role không tồn tại"));

        user.setPassword(this.passwordEncoder.encode(user.getPassword()));
        user.setRole(roleInDB);
		return convertUserToDTO(this.userRepository.save(user));

	}

	public UserResponseDTO findUserById(Long id) {
		return convertUserToDTO(this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id)));
	}

	public void updateUser(Long id, UserRequestDTO inputUser) {
        User userInDB = this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        if(inputUser.getRole() != null) {
            //update role
            userInDB.setRole(inputUser.getRole());
        }

        userInDB.setName(inputUser.getName());
        userInDB.setAddress(inputUser.getAddress());
        this.userRepository.save(userInDB);
	}

	public void deleteUserById(Long id) {
		this.userRepository.deleteById(id);
	}

	public void testJPA() {
		System.out.println("call jpa");
//		Optional<User> userOpt = this.userRepository.findByName("eric1");
		Optional<User> userOpt = this.userRepository.findByNameAndEmail("eric1", "hoidanit@example.com2");

		System.out.println(userOpt.get());
	}

    public List<UserResponseDTO> fetchUsersWithRole(String roleName) {
        List<UserResponseDTO> userList = this.userRepository.findByRole_Name(roleName).stream().map(
                user -> UserResponseDTO.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .address(user.getAddress())
                        .role(new RoleResponseDTO(user.getRole().getId(), user.getRole().getName()))
                        .build()
        ).collect(Collectors.toList());

        return userList;
    }

    public User findUserByEmail(String email) {
        return this.userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}

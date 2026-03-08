package com.example.post.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private Long id;

    private String name;

    private String email;

    private String address;

    private RoleResponseDTO role;
}

package com.example.post.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.example.post.model.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDTO {

    @NotBlank(message = "name không được để trống")
    private String name;

    @NotBlank(message = "address không được để trống")
    private String address;

    private Role role;
}

package com.finpulse.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used when registering a new user. Contains only the fields required to create
 * a record in the `users` table.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserDto {
	@NotBlank(message = "email is required")
	@Email(message = "email must be a valid email address")
	@Size(max = 255)
	private String email;

	@NotBlank(message = "password is required")
	@Size(min = 8, max = 255, message = "password must be between 8 and 255 characters")
	private String password;

	@Size(max = 100)
	private String firstName;

	@Size(max = 100)
	private String lastName;
}

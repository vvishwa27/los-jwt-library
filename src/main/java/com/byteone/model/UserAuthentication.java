package com.byteone.model;

//import javax.validation.constraints.NotBlank;
//import javax.validation.constraints.NotEmpty;
//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class UserAuthentication {
	
	@NotBlank
	@NotEmpty
	@NotNull
	@JsonProperty("user_name")
	private String userName;
	@NotBlank
	@NotEmpty
	@NotNull
	@JsonProperty("password")
	private String password;
}


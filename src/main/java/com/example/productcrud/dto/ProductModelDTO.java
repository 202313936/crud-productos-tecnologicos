package com.example.productcrud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductModelDTO {

	private Integer productModelId;

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 50, message = "El nombre no puede exceder 50 caracteres")
	private String name;

	private String catalogDescription;

	private String instructions;

	private String rowguid;

	private LocalDateTime modifiedDate;
}
package com.example.productcrud.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_model")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_model_id")
	private Integer productModelId;

	@Column(name = "name", nullable = false, length = 50)
	private String namee;

	@Column(name = "catalog_description", columnDefinition = "TEXT")
	private String catalogDescription;

	@Column(name = "instructions", columnDefinition = "TEXT")
	private String instructions;

	@Column(name = "rowguid", nullable = false, unique = true, length = 36)
	private String rowguid;

	@Column(name = "modified_date", nullable = false)
	private LocalDateTime modifiedDate;

	@PrePersist
	protected void onCreate() {
		if (this.rowguid == null || this.rowguid.isEmpty()) {
			this.rowguid = UUID.randomUUID().toString();
		}
		if (this.modifiedDate == null) {
			this.modifiedDate = LocalDateTime.now();
		}
	}

	@PreUpdate
	protected void onUpdate() {
		this.modifiedDate = LocalDateTime.now();
	}
}
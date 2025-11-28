package com.example.productcrud.service;

import com.example.productcrud.dto.ProductModelDTO;
import com.example.productcrud.dto.ProductStatisticsDTO;
import com.example.productcrud.model.ProductModel;
import com.example.productcrud.repository.ProductModelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductModelService {

	private final ProductModelRepository productModelRepository;

	@Transactional(readOnly = true)
	public Page<ProductModelDTO> getAllProductsPaginated(int page, int size, String sortBy, String sortDir) {
		Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		Pageable pageable = PageRequest.of(page, size, sort);

		Page<ProductModel> productsPage = productModelRepository.findAll(pageable);
		return productsPage.map(this::convertToDTO);
	}

	@Transactional(readOnly = true)
	public List<ProductModelDTO> getAllProducts() {
		return productModelRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public ProductModelDTO getProductById(Integer id) {
		ProductModel product = productModelRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
		return convertToDTO(product);
	}

	@Transactional
	public ProductModelDTO createProduct(ProductModelDTO productDTO) {
		if (productModelRepository.existsByName(productDTO.getName())) {
			throw new RuntimeException("Ya existe un producto con ese nombre");
		}

		ProductModel product = convertToEntity(productDTO);
		ProductModel savedProduct = productModelRepository.save(product);
		return convertToDTO(savedProduct);
	}

	@Transactional
	public ProductModelDTO updateProduct(Integer id, ProductModelDTO productDTO) {
		ProductModel existingProduct = productModelRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

		if (!existingProduct.getName().equals(productDTO.getName())
				&& productModelRepository.existsByName(productDTO.getName())) {
			throw new RuntimeException("Ya existe otro producto con ese nombre");
		}

		existingProduct.setName(productDTO.getName());
		existingProduct.setCatalogDescription(productDTO.getCatalogDescription());
		existingProduct.setInstructions(productDTO.getInstructions());

		ProductModel updatedProduct = productModelRepository.save(existingProduct);
		return convertToDTO(updatedProduct);
	}

	@Transactional
	public void deleteProduct(Integer id) {
		if (!productModelRepository.existsById(id)) {
			throw new RuntimeException("Producto no encontrado con ID: " + id);
		}
		productModelRepository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public List<ProductModelDTO> searchProductsByName(String name) {
		return productModelRepository.findByNameContainingIgnoreCase(name).stream().map(this::convertToDTO)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public ProductStatisticsDTO getProductStatistics() {
		ProductStatisticsDTO stats = new ProductStatisticsDTO();

		stats.setTotalProducts(productModelRepository.count());

		LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
		stats.setProductsLast30Days((long) productModelRepository.findRecentProducts(thirtyDaysAgo).size());

		LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
		stats.setProductsLast7Days((long) productModelRepository.findRecentProducts(sevenDaysAgo).size());

		LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
		stats.setProductsToday((long) productModelRepository.findRecentProducts(startOfDay).size());

		List<ProductModel> allProducts = productModelRepository.findAll();
		if (!allProducts.isEmpty()) {
			double avgLength = allProducts.stream().mapToInt(p -> p.getName().length()).average().orElse(0.0);
			stats.setAverageNameLength(Math.round(avgLength * 100.0) / 100.0);
		} else {
			stats.setAverageNameLength(0.0);
		}

		List<ProductStatisticsDTO.MonthlyStatistic> monthlyStats = new ArrayList<>();
		for (int i = 5; i >= 0; i--) {
			LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0)
					.withSecond(0);
			LocalDateTime monthEnd = monthStart.plusMonths(1).minusSeconds(1);

			long count = productModelRepository.findByModifiedDateBetween(monthStart, monthEnd).size();

			ProductStatisticsDTO.MonthlyStatistic monthlyStat = new ProductStatisticsDTO.MonthlyStatistic();
			monthlyStat.setMonth(monthStart.getMonth().getDisplayName(TextStyle.FULL, new Locale("es")));
			monthlyStat.setYear(monthStart.getYear());
			monthlyStat.setCount(count);

			monthlyStats.add(monthlyStat);
		}
		stats.setMonthlyStats(monthlyStats);

		return stats;
	}

	private ProductModelDTO convertToDTO(ProductModel product) {
		ProductModelDTO dto = new ProductModelDTO();
		dto.setProductModelId(product.getProductModelId());
		dto.setName(product.getName());
		dto.setCatalogDescription(product.getCatalogDescription());
		dto.setInstructions(product.getInstructions());
		dto.setRowguid(product.getRowguid());
		dto.setModifiedDate(product.getModifiedDate());
		return dto;
	}

	private ProductModel convertToEntity(ProductModelDTO dto) {
		ProductModel product = new ProductModel();
		product.setProductModelId(dto.getProductModelId());
		product.setName(dto.getName());
		product.setCatalogDescription(dto.getCatalogDescription());
		product.setInstructions(dto.getInstructions());
		product.setRowguid(dto.getRowguid());
		product.setModifiedDate(dto.getModifiedDate());
		return product;
	}
}
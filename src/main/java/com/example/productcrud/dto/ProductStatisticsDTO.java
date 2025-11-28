package com.example.productcrud.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatisticsDTO {

	private Long totalProducts;
	private Long productsLast30Days;
	private Long productsLast7Days;
	private Long productsToday;
	private Double averageNameLength;
	private List<MonthlyStatistic> monthlyStats;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MonthlyStatistic {
		private String month;
		private Integer year;
		private Long count;
	}
}
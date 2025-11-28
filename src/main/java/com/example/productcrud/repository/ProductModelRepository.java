package com.example.productcrud.repository;

import com.example.productcrud.model.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductModelRepository extends JpaRepository<ProductModel, Integer> {

    List<ProductModel> findByNameContainingIgnoreCase(String name);
    
    List<ProductModel> findByModifiedDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(p) FROM ProductModel p WHERE p.modifiedDate >= :startDate")
    Long countByModifiedDateAfter(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT COUNT(p) FROM ProductModel p WHERE p.modifiedDate BETWEEN :startDate AND :endDate")
    Long countByModifiedDateBetween(@Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(p) FROM ProductModel p")
    Long countAllProducts();

    @Query("SELECT p FROM ProductModel p WHERE p.modifiedDate >= :startDate ORDER BY p.modifiedDate DESC")
    List<ProductModel> findRecentProducts(LocalDateTime startDate);

    boolean existsByName(String name);
}
package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Category;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByLabelCategoryIgnoreCase(String labelCategory);
   boolean existsByLabelCategoryIgnoreCaseAndIdCategoryNot(String labelCategory, long idCategory);
   List<Category> findAllByLabelCategoryContainingIgnoreCase(String labelCategory);
}

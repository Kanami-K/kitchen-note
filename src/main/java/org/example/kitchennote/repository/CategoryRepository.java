package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
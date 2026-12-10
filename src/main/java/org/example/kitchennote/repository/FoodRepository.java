package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<Food, Long> {
}
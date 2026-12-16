package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FoodRepository extends JpaRepository<Food, Long> {

    // 名前がぴったり同じ食材を探す(デモの準備で使う)
    Optional<Food> findByName(String name);
}
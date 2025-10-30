package com.snowCool.repositories;

import com.snowCool.model.Challan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChallanRepository extends JpaRepository<Challan, Integer> {
    @Query("SELECT DISTINCT c FROM Challan c LEFT JOIN FETCH c.items")
    List<Challan> findAllWithItems();

    @Query("SELECT c FROM Challan c LEFT JOIN FETCH c.items WHERE c.id = :id")
    Challan findByIdWithItems(@Param("id") int id);
}

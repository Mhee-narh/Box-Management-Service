package com.muminat.Box_management_system.repository;

import com.muminat.Box_management_system.enums.BoxState;
import com.muminat.Box_management_system.model.Box;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoxRepository extends JpaRepository<Box, Long> {
    List<Box> findByStateAndBatteryCapacityGreaterThanEqual(BoxState state, int battery);

    @Query("SELECT DISTINCT b FROM Box b LEFT JOIN FETCH b.items WHERE b.id = :id")
    Optional<Box> findByIdWithItems(@Param("id") Long id);
}

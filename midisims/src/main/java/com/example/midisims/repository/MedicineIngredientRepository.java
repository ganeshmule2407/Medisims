
package com.example.midisims.repository;

import com.example.midisims.model.MedicineIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicineIngredientRepository
        extends JpaRepository<MedicineIngredient, Long> {

    List<MedicineIngredient> findByMedicine_MedicineId(Long medicineId);
}

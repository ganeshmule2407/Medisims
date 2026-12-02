package com.example.midisims.repository;

import com.example.midisims.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    // Find all medicines having the same name and strength.
    List<Medicine> findAllByMedicineNameAndStrength(
            String medicineName,
            String strength
    );

    // Find a medicine using its complete identity.
    Optional<Medicine> findByMedicineNameAndStrengthAndCompositionFingerprint(
            String medicineName,
            String strength,
            String compositionFingerprint
    );
}
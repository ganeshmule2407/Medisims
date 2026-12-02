package com.example.midisims.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "medicine",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_medicine_name_strength_composition",
                columnNames = {
                        "medicine_name",
                        "strength",
                        "composition_fingerprint"
                }
        )
)
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicine_id")
    private Long medicineId;

    @Column(name = "medicine_name")
    private String medicineName;

    @Column(name = "generic_name")
    private String genericName;

    private String strength;

    private String manufacturer;

    // Uniqueness is handled by the composite constraint above.
    @Column(name = "composition_fingerprint")
    private String compositionFingerprint;
}
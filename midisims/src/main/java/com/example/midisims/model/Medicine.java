
package com.example.midisims.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicine_id")
    private Long medicineId;

    private String medicineName;
    private String genericName;
    private String strength;
    private String manufacturer;

    // Identifies the normalized composition of this medicine.
    @Column(unique = true)
    private String compositionFingerprint;
}

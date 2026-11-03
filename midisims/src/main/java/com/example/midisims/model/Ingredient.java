
package com.example.midisims.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "ingredient",
        uniqueConstraints = @UniqueConstraint(
                columnNames = "normalized_name"
        )
)
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ingredientId;

    @Column(name = "normalized_name", nullable = false, unique = true)
    private String normalizedName;
}

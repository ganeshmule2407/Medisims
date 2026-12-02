
package com.example.midisims.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleMedicineRequest {

    private String medicineName;
    private String strength;
    private Integer quantity;
    private List<CompositionItemRequest> composition;
}

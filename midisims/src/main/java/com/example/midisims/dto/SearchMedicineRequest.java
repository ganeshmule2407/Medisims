
package com.example.midisims.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchMedicineRequest {

    private String medicineName;
    private String strength;

    private List<CompositionItemRequest> composition;
}

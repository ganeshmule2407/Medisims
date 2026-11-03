
package com.example.midisims.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PharmacyStockDTO {

    private String pharmacyName;
    private Long quantity;
    private String location;
}

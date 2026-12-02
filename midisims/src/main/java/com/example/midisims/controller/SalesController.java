package com.example.midisims.controller;

import com.example.midisims.dto.BulkSaleRequest;
import com.example.midisims.dto.SalesResponse;
import com.example.midisims.service.BillService;
import com.example.midisims.service.SalesService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
@CrossOrigin(origins = "http://localhost:5173")
public class SalesController {

    private final SalesService salesService;
    private final BillService billService;

    public SalesController(
            SalesService salesService,
            BillService billService) {

        this.salesService =
                salesService;

        this.billService =
                billService;
    }

    @PostMapping("/bulk")
    public ResponseEntity<byte[]> bulkSaleMedicine(
            @RequestBody BulkSaleRequest request,
            @RequestAttribute("pharmacyId") Long pharmacyId) {

        /*
         * First complete the sale.
         */
        SalesResponse saleResponse =
                salesService.bulkSaleMedicine(
                        request,
                        pharmacyId
                );

        /*
         * Then generate the PDF using the saved saleId.
         */
        byte[] pdf =
                billService.generateBill(
                        saleResponse.getSaleId()
                );

        /*
         * Return the PDF directly to frontend/Postman.
         */
        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_PDF
        );

        headers.setContentDisposition(
                ContentDisposition
                        .inline()
                        .filename(
                                "MediSims-Bill-"
                                        + saleResponse
                                        .getSaleId()
                                        + ".pdf"
                        )
                        .build()
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(pdf);
    }

    /*
     * This endpoint will be useful later when
     * the transaction dashboard allows the owner
     * to download an old bill again.
     */
    @GetMapping("/{saleId}/bill")
    public ResponseEntity<byte[]> getBill(
            @PathVariable Long saleId) {

        byte[] pdf =
                billService.generateBill(
                        saleId
                );

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_PDF
        );

        headers.setContentDisposition(
                ContentDisposition
                        .inline()
                        .filename(
                                "MediSims-Bill-"
                                        + saleId
                                        + ".pdf"
                        )
                        .build()
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(pdf);
    }
}
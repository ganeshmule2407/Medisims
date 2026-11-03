package com.example.midisims.controller;

import com.example.midisims.dto.InvoiceExtractionResponse;
import com.example.midisims.service.InvoiceExtractionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/invoice")
@CrossOrigin(origins = "http://localhost:5173")
public class InvoiceController {
    private final InvoiceExtractionService invoiceExtractionService;

    public InvoiceController(InvoiceExtractionService invoiceExtractionService) {
        this.invoiceExtractionService = invoiceExtractionService;
    }

    @PostMapping(
            value = "/extract",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public InvoiceExtractionResponse extractInvoice(
            @RequestParam("file") MultipartFile file) {

        return invoiceExtractionService.extractInvoice(file);
    }
}

package com.example.midisims.service;

import com.example.midisims.dto.InvoiceExtractionResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class InvoiceExtractionService {

    private final RestClient restClient;

    public InvoiceExtractionService(
            @Value("${ocr.service.url}") String ocrServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(ocrServiceUrl)
                .build();
    }

    public InvoiceExtractionResponse extractInvoice(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please upload an invoice image"
            );
        }

        try {
            // Convert MultipartFile into a resource
            ByteArrayResource fileResource =
                    new ByteArrayResource(file.getBytes()) {

                        @Override
                        public String getFilename() {
                            return file.getOriginalFilename();
                        }
                    };

            // Set headers for the image part
            HttpHeaders fileHeaders = new HttpHeaders();
            fileHeaders.setContentType(
                    MediaType.APPLICATION_OCTET_STREAM
            );

            HttpEntity<ByteArrayResource> filePart =
                    new HttpEntity<>(fileResource, fileHeaders);

            // Prepare multipart request
            MultiValueMap<String, Object> requestBody =
                    new LinkedMultiValueMap<>();

            requestBody.add("file", filePart);

            // Send image to Python OCR service
            return restClient.post()
                    .uri("/extract-invoice")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(requestBody)
                    .retrieve()
                    .body(InvoiceExtractionResponse.class);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read uploaded invoice image",
                    e
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to communicate with invoice OCR service",
                    e
            );
        }
    }
}
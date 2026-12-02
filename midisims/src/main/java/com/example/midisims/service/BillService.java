package com.example.midisims.service;

import com.example.midisims.model.Sale;
import com.example.midisims.model.SaleBatchAllocation;
import com.example.midisims.model.SaleItem;
import com.example.midisims.repository.SaleRepository;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

@Service
public class BillService {

    private final SaleRepository saleRepository;

    public BillService(
            SaleRepository saleRepository) {

        this.saleRepository =
                saleRepository;
    }

    public byte[] generateBill(Long saleId) {

        Sale sale =
                saleRepository
                        .findById(saleId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Sale not found"
                                )
                        );

        try {

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    outputStream
            );

            document.open();

            // -----------------------------
            // BILL HEADER
            // -----------------------------

            Font titleFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            18
                    );

            Paragraph title =
                    new Paragraph(
                            "MEDISIMS PHARMACY",
                            titleFont
                    );

            title.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(title);

            Paragraph billTitle =
                    new Paragraph(
                            "Medicine Sale Bill"
                    );

            billTitle.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(billTitle);

            document.add(
                    new Paragraph(" ")
            );

            document.add(
                    new Paragraph(
                            "Sale ID: "
                                    + sale.getSaleId()
                    )
            );

            document.add(
                    new Paragraph(
                            "Date: "
                                    + sale.getSaleDate()
                    )
            );

            document.add(
                    new Paragraph(
                            "Pharmacy ID: "
                                    + sale.getPharmacyId()
                    )
            );

            document.add(
                    new Paragraph(" ")
            );

            // -----------------------------
            // TABLE
            // -----------------------------

            PdfPTable table =
                    new PdfPTable(5);

            table.setWidthPercentage(100);

            addHeaderCell(
                    table,
                    "Medicine"
            );

            addHeaderCell(
                    table,
                    "Batch"
            );

            addHeaderCell(
                    table,
                    "Quantity"
            );

            addHeaderCell(
                    table,
                    "Price"
            );

            addHeaderCell(
                    table,
                    "Amount"
            );

            // -----------------------------
            // SALE ITEMS
            // -----------------------------

            for (SaleItem item :
                    sale.getItems()) {

                String medicineName =
                        item.getMedicine()
                                .getMedicineName();

                for (SaleBatchAllocation allocation :
                        item.getBatchAllocations()) {

                    BigDecimal price =
                            allocation
                                    .getSellingPrice();

                    BigDecimal quantity =
                            BigDecimal.valueOf(
                                    allocation
                                            .getQuantityConsumed()
                            );

                    BigDecimal amount =
                            price.multiply(
                                    quantity
                            );

                    table.addCell(
                            medicineName
                    );

                    table.addCell(
                            allocation
                                    .getBatch()
                                    .getBatchNumber()
                    );

                    table.addCell(
                            String.valueOf(
                                    allocation
                                            .getQuantityConsumed()
                            )
                    );

                    table.addCell(
                            "₹ " + price
                    );

                    table.addCell(
                            "₹ " + amount
                    );
                }
            }

            document.add(table);

            document.add(
                    new Paragraph(" ")
            );

            // -----------------------------
            // TOTAL
            // -----------------------------

            Font totalFont =
                    FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            14
                    );

            Paragraph total =
                    new Paragraph(
                            "TOTAL AMOUNT: ₹ "
                                    + sale.getTotalAmount(),
                            totalFont
                    );

            total.setAlignment(
                    Element.ALIGN_RIGHT
            );

            document.add(total);

            document.add(
                    new Paragraph(" ")
            );

            Paragraph thankYou =
                    new Paragraph(
                            "Thank you for visiting MediSims Pharmacy."
                    );

            thankYou.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(
                    thankYou
            );

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to generate bill",
                    e
            );
        }
    }

    private void addHeaderCell(
            PdfPTable table,
            String text) {

        Font headerFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD
                );

        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text,
                                headerFont
                        )
                );

        table.addCell(cell);
    }
}
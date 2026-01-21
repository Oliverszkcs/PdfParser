package org.example.pdfparserdocling.Controllers;

import com.fasterxml.jackson.core.json.JsonWriteFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.pdfparserdocling.Model.InvoiceRow;
import org.example.pdfparserdocling.Repositories.InvoiceIdRepository;
import org.example.pdfparserdocling.Repositories.InvoiceRowRepository;
import org.example.pdfparserdocling.Services.InvoiceService;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceRowRepository invoiceRowRepository;
    private final InvoiceIdRepository invoiceIdRepository;

    public InvoiceController(InvoiceService invoiceService, InvoiceRowRepository invoiceRowRepository, InvoiceIdRepository invoiceIdRepository) {
        this.invoiceService = invoiceService;
        this.invoiceRowRepository = invoiceRowRepository;
        this.invoiceIdRepository = invoiceIdRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(@RequestParam("file") MultipartFile file) {
        try {
            invoiceService.callDocling(file);
            return ResponseEntity.ok("PDF sikeresen feldolgozva és elmentve");
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Hiba: " + e.getMessage());
        }
    }

    @PostMapping("/add")
    public ResponseEntity<String> addInvoiceJson(@Validated @RequestBody InvoiceRow row) {
        System.out.println("Received invoice: " + row);
        try {
            return ResponseEntity.ok(invoiceService.addInvoiceRow(row));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Hiba: " + e.getMessage());
        }
    }

    @PostMapping("/parse")
    public ResponseEntity<String> parsePdf(@RequestParam("file") MultipartFile file) {
        try {
            String jsonResult = invoiceService.processPdf(file);
            return ResponseEntity.ok(jsonResult);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Hiba: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/edit")
    public ResponseEntity<String> updateInvoiceRow(@RequestBody InvoiceRow invoiceRow,@PathVariable Long id) {
        try {
            return ResponseEntity.ok("Changed values " + invoiceService.updateInvoiceRow(invoiceRow,id).toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Hiba: " + e.getMessage());
        }
    }



    @GetMapping("/getFromLicenseKey")
    public ResponseEntity<List<InvoiceRow>> getAllInvoices(
            @RequestParam("licenseKey") String licenseKey,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {

        List<InvoiceRow> allInvoices;
        if ((licenseKey == null || licenseKey.isEmpty()) &&
                (startDate == null || startDate.isEmpty()) &&
                (endDate == null || endDate.isEmpty())) {
            allInvoices = invoiceRowRepository.findAll();
        }
        else if ((licenseKey != null && !(licenseKey.isEmpty())) &&
                (startDate == null || startDate.isEmpty()) &&
                (endDate == null || endDate.isEmpty())) {
            allInvoices = invoiceService.findGivenLicenseKeyInvoice(licenseKey);
        }

        else {
            try {
                allInvoices = invoiceService.getAllInvoiceWithLicenseKey(licenseKey, startDate, endDate);
                return ResponseEntity.ok(allInvoices);
            } catch (Exception e) {
                return ResponseEntity.badRequest().build();
            }
        }

        return ResponseEntity.ok(allInvoices);
    }
}
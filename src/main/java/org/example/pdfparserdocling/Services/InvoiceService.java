package org.example.pdfparserdocling.Services;

import org.example.pdfparserdocling.Helpers.PdfToImageConverter;
import org.example.pdfparserdocling.Model.InvoiceRow;
import org.example.pdfparserdocling.Model.LicensePlate;
import org.example.pdfparserdocling.Repositories.FaultyRowRepository;
import org.example.pdfparserdocling.Repositories.InvoiceRowRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import java.util.*;

@Service
public class InvoiceService {

    private final InvoiceRowRepository repository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final LicensePlateService licenseService;
    private final FaultyRowRepository faultyRowRepository;
    private final PdfToImageConverter pdfConverter;

    private final OllamaClient ollamaClient;
    private final InvoiceRowRepository invoiceRowRepository;


    private final String PYTHON_API_URL = "http://localhost:8000/extract_invoices";

    public InvoiceService(InvoiceRowRepository repository,
                          LicensePlateService licenseService,
                          FaultyRowRepository faultyRowRepository, PdfToImageConverter pdfConverter, OllamaClient ollamaClient, InvoiceRowRepository invoiceRowRepository) {

        this.repository = repository;
        this.licenseService = licenseService;
        this.faultyRowRepository = faultyRowRepository;
        this.pdfConverter = pdfConverter;
        this.ollamaClient = ollamaClient;
        this.invoiceRowRepository = invoiceRowRepository;

        this.objectMapper = new ObjectMapper();
        this.restTemplate = new RestTemplate();
    }



    public void callDocling(MultipartFile file){
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", file.getResource());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(PYTHON_API_URL, requestEntity, String.class);
            String json = response.getBody();

            saveInvoiceJson(json);

        } catch (Exception e) {
            throw new RuntimeException("Error calling Docling API: " + e.getMessage(), e);
        }
    }
    public void saveInvoiceJson(String json) throws Exception {

        Map<String, Object> apiResponse = objectMapper.readValue(json,
                new TypeReference<Map<String, Object>>() {});

        if (!"success".equals(apiResponse.get("status"))) {
            throw new RuntimeException("Python API error: " + apiResponse.get("message"));
        }

        List<Map<String, Object>> data = (List<Map<String, Object>>) apiResponse.get("data");

        List<InvoiceRow> allRows = new ArrayList<>();
        List<InvoiceRow> faultyRows = new ArrayList<>();

        for (Map<String, Object> invoiceTable : data) {
            String licensePlate = (String) invoiceTable.get("license_plate");
            List<Map<String, Object>> rows = (List<Map<String, Object>>) invoiceTable.get("rows");

            if (rows != null) {
                for (Map<String, Object> rowData : rows) {

                    InvoiceRow row = new InvoiceRow();
                    row.setLicensePlate(licensePlate);
                    row.setDescription((String) rowData.get("description"));
                    row.setDate((String) rowData.get("date"));

                    row.setSource_invoice(rowData.getOrDefault("source_invoice", " ").toString());
                    row.setNet_amount(((Number) rowData.getOrDefault("net_amount", 0.0)).doubleValue());
                    row.setVat_percent(((Number) rowData.getOrDefault("vat_percent", 0.0)).doubleValue());
                    row.setVat_amount(((Number) rowData.getOrDefault("vat_amount", 0.0)).doubleValue());
                    row.setTotal_amount(((Number) rowData.getOrDefault("total_amount", 0.0)).doubleValue());

                    row.setIs_suspicious((Boolean) rowData.getOrDefault("is_suspicious", true));

                    if (!licenseService.isContained(licensePlate)) {
                        LicensePlate plate = new LicensePlate(licensePlate, " ");
                        licenseService.save(plate);
                    }

                    if (row.isIs_suspicious()) {
                        faultyRows.add(row);
                    } else {
                        allRows.add(row);
                    }
                }
            }
        }

        if (!allRows.isEmpty()) repository.saveAll(allRows);
        if (!faultyRows.isEmpty()) faultyRowRepository.saveAll(faultyRows);
    }



    public String processPdf(MultipartFile file) throws Exception {
        //  PDF → Base64 képek


        if (ollamaClient.isMock()) {
            System.out.println("🔹 MOCK MODE aktív – PDF feldolgozás SKIPPELVE");
            return "MOCK MODE: PDF feldolgozás nem történt meg";
        }

        List<String> base64Images = new ArrayList<>();
        List<BufferedImage> images = PdfToImageConverter.convertPdfToImages(file.getInputStream());

        for (BufferedImage img : images) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            base64Images.add(Base64.getEncoder().encodeToString(baos.toByteArray()));
        }

        //  OllamaClient hívás
        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-ocr");
        body.put("prompt", "Extract all text from the image and convert it to HTML precisely:");
        body.put("stream", false);
        body.put("images", base64Images);

        String ocrHtml = ollamaClient.generate(body).block();

        //  HTML → JSON
        String json = parseHtmlToJson(ocrHtml);

        //  JSON mentés DB-be
        saveInvoiceJson(json);

        return "OCR feldolgozva és mentve, JSON mentve DB-be";
    }


    public String parseHtmlToJson(String html) throws Exception {
        Document doc = Jsoup.parse(html);

        List<Map<String, Object>> invoiceTables = new ArrayList<>();
        Elements tables = doc.select("table");

        for (Element table : tables) {

            Map<String, Object> invoice = new HashMap<>();
            List<Map<String, Object>> rowsJson = new ArrayList<>();

            String licensePlate = extractLicensePlate(table.text());
            invoice.put("license_plate", licensePlate);

            Elements rows = table.select("tr");

            for (Element row : rows) {
                Elements cells = row.select("td");
                if (cells.size() < 4) continue;

                Map<String, Object> item = new HashMap<>();

                item.put("description", cells.get(1).text());
                item.put("date", normalizeDate(cells.get(2).text()));
                item.put("net_amount", parseMoney(cells.get(3).text()));
                item.put("vat_percent", parsePercent(cells.get(4).text()));
                item.put("vat_amount", parseMoney(cells.get(5).text()));
                item.put("total_amount", parseMoney(cells.get(6).text()));

                item.put("source_invoice", "");
                item.put("is_suspicious", false);

                rowsJson.add(item);
            }

            invoice.put("rows", rowsJson);
            invoiceTables.add(invoice);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", invoiceTables);

        return new ObjectMapper().writeValueAsString(result);
    }

    public List<InvoiceRow> getAllInvoiceWithLicenseKey(String licenseKey, String startDate, String endDate) {
        if (licenseKey == null || licenseKey.isBlank()) {
            return repository.findAllInIntervallum(startDate, endDate);
        }
        return repository.findAllFilteredInvoices(licenseKey, startDate, endDate);
    }

    public List<InvoiceRow> findGivenLicenseKeyInvoice(String licenseKey) {
        return repository.findGivenLicenseKeyInvoice(licenseKey);
    }

    public List<String> updateInvoiceRow(InvoiceRow invoiceRow, Long id) {

        InvoiceRow existingRow = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("InvoiceRow not found: " + id));

        List<String> changedFields = new ArrayList<>();

        if (invoiceRow.getDescription() != null
                && !invoiceRow.getDescription().equals(existingRow.getDescription())) {
            existingRow.setDescription(invoiceRow.getDescription());
            changedFields.add("description");
        }
        if (invoiceRow.getNet_amount() != null
                && !invoiceRow.getNet_amount().equals(existingRow.getNet_amount())) {
            existingRow.setNet_amount(invoiceRow.getNet_amount());
            changedFields.add("net_amount");
        }
        if (invoiceRow.getVat_percent() != null
                && !invoiceRow.getVat_percent().equals(existingRow.getVat_percent())) {
            existingRow.setVat_percent(invoiceRow.getVat_percent());
            changedFields.add("vat_percent");
        }
        if (invoiceRow.getVat_amount() != null
                && !invoiceRow.getVat_amount().equals(existingRow.getVat_amount())) {
            existingRow.setVat_amount(invoiceRow.getVat_amount());
            changedFields.add("vat_amount");
        }
        if (invoiceRow.getTotal_amount() != null
                && !invoiceRow.getTotal_amount().equals(existingRow.getTotal_amount())) {
            existingRow.setTotal_amount(invoiceRow.getTotal_amount());
            changedFields.add("total_amount");
        }
        if (invoiceRow.getDate() != null
                && !invoiceRow.getDate().equals(existingRow.getDate())) {
            existingRow.setDate(invoiceRow.getDate());
            changedFields.add("date");
        }
        if (invoiceRow.isIs_suspicious() != existingRow.isIs_suspicious()) {
            existingRow.setIs_suspicious(invoiceRow.isIs_suspicious());
            changedFields.add("is_suspicious");
        }

        repository.save(existingRow);

        return changedFields;
    }


    public String addInvoiceRow(InvoiceRow row) {
        if (row.getLicensePlate() == null || row.getLicensePlate().isEmpty()) {
            return("Error during new Invoice processing: Data is required");
        }
        repository.save(row);
        return "Invoice added successfully";
    }



    private String extractLicensePlate(String text) {
        return "UNKNOWN";
    }

    private String normalizeDate(String text) {
        return text.trim();
    }

    private double parseMoney(String text) {
        try { return Double.parseDouble(text.replace(",", ".").replaceAll("[^0-9.]", "")); }
        catch (Exception e) { return 0.0; }
    }

    private double parsePercent(String text) {
        try { return Double.parseDouble(text.replace("%", "").trim()); }
        catch (Exception e) { return 0.0; }
    }
}

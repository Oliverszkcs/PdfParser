package org.example.pdfparserdocling.Model;

import jakarta.persistence.*;
import org.antlr.v4.runtime.misc.NotNull;

@Entity
@Table(name = "invoice_rows")
public class InvoiceRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String licensePlate;
    @Column(length = 1000)
    private String description;
    private Double net_amount;
    private Double vat_percent;
    private Double vat_amount;
    private Double total_amount;
    private String date;
    private String source_invoice;
    private boolean is_suspicious;

    public InvoiceRow() {}

    public boolean isIs_suspicious() {
        return is_suspicious;
    }

    public void setIs_suspicious(boolean is_suspicious) {
        this.is_suspicious = is_suspicious;
    }

    public InvoiceRow(String licensePlate, String description,
                      Double net_amount, Double vat_percent, Double vat_amount,
                      Double total_amount, String date, boolean isSuspicious) {
        this.licensePlate = licensePlate;
        this.description = description;
        this.net_amount = net_amount;
        this.vat_percent = vat_percent;
        this.vat_amount = vat_amount;
        this.total_amount = total_amount;
        this.date = date;
        is_suspicious = isSuspicious;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }


    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getNet_amount() { return net_amount; }
    public void setNet_amount(Double net_amount) { this.net_amount = net_amount; }

    public Double getVat_percent() { return vat_percent; }
    public void setVat_percent(Double vat_percent) { this.vat_percent = vat_percent; }


    public String getSource_invoice() { return source_invoice; }
    public void setSource_invoice(String source_invoice) { this.source_invoice = source_invoice; }

    public Double getVat_amount() { return vat_amount; }
    public void setVat_amount(Double vat_amount) { this.vat_amount = vat_amount; }

    public Double getTotal_amount() { return total_amount; }
    public void setTotal_amount(Double grossAmount) { this.total_amount = grossAmount; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
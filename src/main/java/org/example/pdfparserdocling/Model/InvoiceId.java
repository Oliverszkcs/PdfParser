package org.example.pdfparserdocling.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;

@Entity
@Table(name="invoice_id")
public class InvoiceId {

    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long Id;

    public String invoiceId;
    public InvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public InvoiceId() {

    }

    public Long getId() {
        return Id;
    }
    public String getInvoiceId() {
        return invoiceId;
    }
    public void setId(Long id) {
        Id = id;
    }
    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }



}
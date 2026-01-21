package org.example.pdfparserdocling.Repositories;

import org.example.pdfparserdocling.Model.InvoiceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceIdRepository  extends JpaRepository<InvoiceId, Long> {
}

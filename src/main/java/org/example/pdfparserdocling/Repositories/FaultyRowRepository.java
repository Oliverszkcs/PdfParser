package org.example.pdfparserdocling.Repositories;

import jakarta.persistence.Table;
import org.example.pdfparserdocling.Model.InvoiceRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FaultyRowRepository extends JpaRepository<InvoiceRow,Long> {

}

package org.example.pdfparserdocling.Repositories;

import org.example.pdfparserdocling.Model.InvoiceRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Repository
public interface InvoiceRowRepository extends JpaRepository<InvoiceRow, Long> {



    @Query("""
    SELECT i
    FROM InvoiceRow i
    WHERE i.licensePlate = :licenseKey
      AND (
              (i.date >= :startDate AND i.date <= :endDate)
           AND (:startDate IS NOT NULL AND :endDate IS NOT NULL)
      )
    ORDER BY i.date DESC
""")
    List<InvoiceRow> findAllFilteredInvoices(
            @RequestParam(required = false) String licenseKey,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate);



    @Query("""
    SELECT i
    FROM InvoiceRow i
    WHERE i.licensePlate = :licenseKey
""")
    List<InvoiceRow> findGivenLicenseKeyInvoice(
            @Param("licenseKey") String licenseKey
    );


    @Query("""
    SELECT i
    FROM InvoiceRow i
    WHERE i.date >= :startDate AND i.date <= :endDate
""")
    List<InvoiceRow> findAllInIntervallum(String startDate, String endDate);
}
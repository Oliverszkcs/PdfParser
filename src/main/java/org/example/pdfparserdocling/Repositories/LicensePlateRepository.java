package org.example.pdfparserdocling.Repositories;

import org.example.pdfparserdocling.Model.LicensePlate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LicensePlateRepository extends JpaRepository<LicensePlate,Long> {

}

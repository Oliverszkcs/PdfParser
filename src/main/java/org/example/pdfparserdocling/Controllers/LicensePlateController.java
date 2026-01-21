package org.example.pdfparserdocling.Controllers;

import org.example.pdfparserdocling.Model.LicensePlate;
import org.example.pdfparserdocling.Repositories.LicensePlateRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/licenseplate")
public class LicensePlateController {

    private final LicensePlateRepository licensePlateRepository;

    public LicensePlateController(LicensePlateRepository licensePlateRepository) {
        this.licensePlateRepository = licensePlateRepository;
    }

    @GetMapping("/getAll")
    public List<LicensePlate> getAllPlates() {
        return licensePlateRepository.findAll();
    }
}

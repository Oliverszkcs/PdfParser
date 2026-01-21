package org.example.pdfparserdocling.Services;

import org.example.pdfparserdocling.Model.LicensePlate;
import org.example.pdfparserdocling.Repositories.LicensePlateRepository;
import org.springframework.stereotype.Service;

@Service
public class LicensePlateService {
    private LicensePlateRepository repository;

    public LicensePlateService(LicensePlateRepository repository) {
        this.repository = repository;
    }

    public boolean isContained(String plate){
        boolean isPlate = false;
        for( int i = 0; i <repository.count() ; i++){
            if(repository.findAll().get(i).getLicensePlate().equals(plate)){
                isPlate = true;
            }
        }
        return isPlate;
    }
    
    
    public Object save(LicensePlate plate){
        return repository.save(plate);
    }
}

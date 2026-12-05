package com.commercialcards.organization_service.OSController;

import com.commercialcards.organization_service.OSDto.CompanyPaginatedResponse;
import com.commercialcards.organization_service.OSDto.CompanyRequest;
import com.commercialcards.organization_service.OSDto.CompanyResponse;
import com.commercialcards.organization_service.OSDto.CompanyUpdateRequest;
import com.commercialcards.organization_service.OSEntity.Company;
import com.commercialcards.organization_service.OSService.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Blob;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }


    @PostMapping("/registerCompany")
    public ResponseEntity<CompanyResponse> registerCompany(@Valid @RequestBody CompanyRequest companyRequest){
        CompanyResponse companyResponse = companyService.companyRegistration(companyRequest);
        return new ResponseEntity<>(companyResponse, HttpStatus.CREATED);
    }

    @GetMapping("/companies/{companyId}")
    public ResponseEntity<CompanyResponse> findCompanyByUUID (@PathVariable UUID companyId) throws RuntimeException{
        try {
            CompanyResponse companyByUuid = companyService.findCompanyByUuid(companyId);
            return new ResponseEntity<>(companyByUuid, HttpStatus.OK);
        } catch (RuntimeException e) {
            throw new RuntimeException("Internal Server Error");
        }

    }

    @PutMapping("/companies/updateCompany/{companyId}")
    public ResponseEntity<CompanyResponse> updateCompanyByCompanyName(@PathVariable UUID companyId,
                                                                      @RequestBody CompanyUpdateRequest companyName){
        CompanyResponse companyResponse = companyService.updateCompanyName(companyId,companyName);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);

    }

    @PatchMapping("/companies/{companyId}/activate") //patch mapping because we only modify company status  and not other fields from pending to activate
    public ResponseEntity<CompanyResponse> activateCompany(@PathVariable UUID companyId){
        CompanyResponse companyResponse = companyService.activateCompany(companyId);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);
        
    }
    @PatchMapping("/companies/{companyId}/suspend") //patch mapping because we only modify company status  and not other fields from pending to activate
    public ResponseEntity<CompanyResponse> suspendCompany(@PathVariable UUID companyId){
        CompanyResponse companyResponse = companyService.suspendCompany(companyId);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);

    }
    @PatchMapping("/companies/{companyId}/reactivate") //patch mapping because we only modify company status  and not other fields from pending to activate
    public ResponseEntity<CompanyResponse> reactivateCompany(@PathVariable UUID companyId){
        CompanyResponse companyResponse = companyService.reactivateCompany(companyId);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);

    }
    @PatchMapping("/companies/{companyId}/deactivate") //patch mapping because we only modify company status  and not other fields from pending to activate
    public ResponseEntity<CompanyResponse> deactivateCompany(@PathVariable UUID companyId){
        CompanyResponse companyResponse = companyService.deactivateCompany(companyId);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);

    }
    @PatchMapping("/companies/{companyId}/close") //patch mapping because we only modify company status  and not other fields from pending to activate
    public ResponseEntity<CompanyResponse> closeCompany(@PathVariable UUID companyId){
        CompanyResponse companyResponse = companyService.closeCompany(companyId);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);

    }

    @GetMapping("/companies/getAllCompanies")
    public ResponseEntity<CompanyPaginatedResponse> getAllCompanies(@RequestParam int pageNumber, @RequestParam int pageSize){
        CompanyPaginatedResponse companyResponse = companyService.getAllCompanies(pageNumber,pageSize);
        return new ResponseEntity<>(companyResponse,HttpStatus.OK);
    }

}

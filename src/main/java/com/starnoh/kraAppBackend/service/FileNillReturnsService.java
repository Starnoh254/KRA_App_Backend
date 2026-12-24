package com.starnoh.kraAppBackend.service;

import com.starnoh.kraAppBackend.dto.FileReturnsDto;
import com.starnoh.kraAppBackend.dto.KraRequest;
import com.starnoh.kraAppBackend.dto.TaxpayerDetails;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
public class FileNillReturnsService {

    private final KraAuthService kraAuthService;

    public FileNillReturnsService(KraAuthService kraAuthService) {
        this.kraAuthService = kraAuthService;
    }

    public String fileReturns(FileReturnsDto request) {

        RestTemplate restTemplate = new RestTemplate();

        String accessToken;
        try {
            accessToken = kraAuthService.getAccessToken();
        } catch (RuntimeException e) {
            throw filingFailure();
        }
        if (accessToken == null || accessToken.isBlank()) {
            throw filingFailure();
        }

        return submit(request, accessToken, restTemplate);
    }

    private String submit(FileReturnsDto request, String accessToken, RestTemplate restTemplate) {
        try {
            String url = "https://sbx.kra.go.ke/dtd/return/v1/nil";
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String , Map<String , Object> > mainBody = new HashMap<>();
            Map<String , Object> body = new HashMap<>();

            /*

              For now , we want to create an application that files nill returns for individual resident with no income
              taxPayerPIN = KRA PIN

              obligationCode = Obligation unique identifier tied to a certain tax obligation.
                Possible Values:
                "1" - Income Tax - Individual Resident
                "2" - Income Tax - Individual Non-Resident
                "3" - Income Tax - Individual Partnership
                "4" - Income Tax - Company
                "5" - Value Added Tax (VAT)
                "6" - Income Tax - PAYE
                "7" - Excise
                "8" - Income Tax - Rent Income (MRI)



                month = Month of the respective monthly return for which taxpayer wants to file NIL return (in two digit format e.g. "01" for January)

                NOTE - For annual returns, indicate the month as per the accounting period e.g. For Individual Returns the value should be "12" for December

                year = Year of the respective monthly return for which taxpayer wants to file NIL return (in four digit format e.g. "2025")



            * */


            String taxPayerPIN = request.getTaxPayerPIN();
            String obligationCode = "1";
            String month = "12";
            String year = "2024";

            TaxpayerDetails details = new TaxpayerDetails();
            details.setTaxpayerPIN(taxPayerPIN);
            details.setObligationCode(obligationCode);
            details.setMonth(month);
            details.setYear(year);

            KraRequest requestBody = new KraRequest();
            requestBody.setTaxpayerDetails(details);

//            body.put("TaxpayerPIN" , taxPayerPIN);
//            body.put("ObligationCode" , obligationCode);
//            body.put("Month" , month);
//            body.put("Year" , year);
//
//            mainBody.put("TAXPAYERDETAILS" , body);

            HttpEntity<KraRequest> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, entity, String.class);

            if(!response.getStatusCode().is2xxSuccessful()){
                throw filingFailure();
            }

            return response.getBody();
        } catch (RestClientException e) {
            throw filingFailure();
        }
    }

    private ResponseStatusException filingFailure() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "KRA filing could not be confirmed.");
    }
}

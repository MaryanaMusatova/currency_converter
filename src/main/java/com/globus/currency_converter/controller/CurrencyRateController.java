package com.globus.currency_converter.controller;

import com.globus.currency_converter.dto.ConversionRequestDto;
import com.globus.currency_converter.dto.ConversionResponseDto;
import com.globus.currency_converter.dto.CurrencyRateDto;
import com.globus.currency_converter.service.CurrencyRateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currency-rates")
public class CurrencyRateController {

    @Autowired
    private CurrencyRateService currencyRateService;

    @GetMapping
    public ResponseEntity<List<CurrencyRateDto>> getAllRates() {
        List<CurrencyRateDto> rates = currencyRateService.findAll();
        return ResponseEntity.ok(rates);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CurrencyRateDto> getRateById(@PathVariable Long id) {
        CurrencyRateDto rate = currencyRateService.findById(id);
        return ResponseEntity.ok(rate);
    }

    @GetMapping("/code/{currencyCode}")
    public ResponseEntity<CurrencyRateDto> getRateByCode(@PathVariable String currencyCode) {
        CurrencyRateDto rate = currencyRateService.findByCurrencyCode(currencyCode);
        return ResponseEntity.ok(rate);
    }

    @PostMapping
    public ResponseEntity<CurrencyRateDto> createRate(@Valid @RequestBody CurrencyRateDto currencyRateDto) {
        CurrencyRateDto created = currencyRateService.create(currencyRateDto);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CurrencyRateDto> updateRate(@PathVariable Long id,
                                                      @Valid @RequestBody CurrencyRateDto currencyRateDto) {
        CurrencyRateDto updated = currencyRateService.update(id, currencyRateDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRate(@PathVariable Long id) {
        currencyRateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/convert")
    public ResponseEntity<ConversionResponseDto> convertCurrency(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam java.math.BigDecimal amount) {

        ConversionRequestDto request = new ConversionRequestDto();
        request.setFromCurrency(from);
        request.setToCurrency(to);
        request.setAmount(amount);

        ConversionResponseDto result = currencyRateService.convertCurrency(request);
        return ResponseEntity.ok(result);
    }
}
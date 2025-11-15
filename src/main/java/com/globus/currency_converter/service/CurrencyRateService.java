package com.globus.currency_converter.service;

import com.globus.currency_converter.dto.ConversionRequestDto;
import com.globus.currency_converter.dto.ConversionResponseDto;
import com.globus.currency_converter.dto.CurrencyRateDto;

import java.util.List;

public interface CurrencyRateService {

    List<CurrencyRateDto> findAll();

    CurrencyRateDto findById(Long id);

    CurrencyRateDto findByCurrencyCode(String currencyCode);

    CurrencyRateDto create(CurrencyRateDto currencyRateDto);

    CurrencyRateDto update(Long id, CurrencyRateDto currencyRateDto);

    void delete(Long id);

    ConversionResponseDto convertCurrency(ConversionRequestDto conversionRequest);

    void updateRatesFromCbr();

    void fakeUpdateRates();
}
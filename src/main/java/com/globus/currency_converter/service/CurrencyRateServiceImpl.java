package com.globus.currency_converter.service;

import com.globus.currency_converter.dto.ConversionRequestDto;
import com.globus.currency_converter.dto.ConversionResponseDto;
import com.globus.currency_converter.dto.CurrencyRateDto;
import com.globus.currency_converter.entity.CurrencyRate;
import com.globus.currency_converter.exception.CurrencyRateAlreadyExistsException;
import com.globus.currency_converter.exception.CurrencyRateNotFoundException;
import com.globus.currency_converter.exception.ExternalServiceException;
import com.globus.currency_converter.repository.CurrencyRateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CurrencyRateServiceImpl implements CurrencyRateService {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyRateServiceImpl.class);

    @Autowired
    private CurrencyRateRepository currencyRateRepository;

    @Autowired
    private CbrXmlParserServiceImpl cbrXmlParserService;

    @Override
    public List<CurrencyRateDto> findAll() {
        List<CurrencyRate> rates = currencyRateRepository.findAll();
        return rates.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CurrencyRateDto findById(Long id) {
        CurrencyRate currencyRate = currencyRateRepository.findById(id)
                .orElseThrow(() -> new CurrencyRateNotFoundException("Currency rate not found with id: " + id));
        return convertToDto(currencyRate);
    }

    @Override
    public CurrencyRateDto findByCurrencyCode(String currencyCode) {
        CurrencyRate currencyRate = currencyRateRepository.findByCurrencyCode(currencyCode)
                .orElseThrow(() -> new CurrencyRateNotFoundException("Currency rate not found with code: " + currencyCode));
        return convertToDto(currencyRate);
    }

    @Override
    @Transactional
    public CurrencyRateDto create(CurrencyRateDto currencyRateDto) {
        if (currencyRateRepository.existsByCurrencyCode(currencyRateDto.getCurrencyCode())) {
            throw new CurrencyRateAlreadyExistsException("Currency rate already exists with code: " + currencyRateDto.getCurrencyCode());
        }

        CurrencyRate currencyRate = convertToEntity(currencyRateDto);
        CurrencyRate saved = currencyRateRepository.save(currencyRate);
        logger.info("Created new currency rate: {}", saved.getCurrencyCode());

        return convertToDto(saved);
    }

    @Override
    @Transactional
    public CurrencyRateDto update(Long id, CurrencyRateDto currencyRateDto) {
        CurrencyRate existing = currencyRateRepository.findById(id)
                .orElseThrow(() -> new CurrencyRateNotFoundException("Currency rate not found with id: " + id));

        if (!existing.getCurrencyCode().equals(currencyRateDto.getCurrencyCode()) &&
                currencyRateRepository.existsByCurrencyCode(currencyRateDto.getCurrencyCode())) {
            throw new CurrencyRateAlreadyExistsException("Currency rate already exists with code: " + currencyRateDto.getCurrencyCode());
        }

        existing.setCurrencyCode(currencyRateDto.getCurrencyCode());
        existing.setCurrencyName(currencyRateDto.getCurrencyName());
        existing.setExchangeRate(currencyRateDto.getExchangeRate());
        existing.setNominal(currencyRateDto.getNominal());

        CurrencyRate updated = currencyRateRepository.save(existing);
        logger.info("Updated currency rate: {}", updated.getCurrencyCode());

        return convertToDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!currencyRateRepository.existsById(id)) {
            throw new CurrencyRateNotFoundException("Currency rate not found with id: " + id);
        }
        currencyRateRepository.deleteById(id);
        logger.info("Deleted currency rate with id: {}", id);
    }

    @Override
    public ConversionResponseDto convertCurrency(ConversionRequestDto conversionRequest) {
        CurrencyRate fromRate = currencyRateRepository.findByCurrencyCode(conversionRequest.getFromCurrency())
                .orElseThrow(() -> new CurrencyRateNotFoundException("Currency rate not found for: " + conversionRequest.getFromCurrency()));

        CurrencyRate toRate = currencyRateRepository.findByCurrencyCode(conversionRequest.getToCurrency())
                .orElseThrow(() -> new CurrencyRateNotFoundException("Currency rate not found for: " + conversionRequest.getToCurrency()));

        BigDecimal amountInRub = conversionRequest.getAmount()
                .multiply(fromRate.getExchangeRate())
                .divide(BigDecimal.valueOf(fromRate.getNominal()), 4, RoundingMode.HALF_UP);

        BigDecimal convertedAmount = amountInRub
                .multiply(BigDecimal.valueOf(toRate.getNominal()))
                .divide(toRate.getExchangeRate(), 4, RoundingMode.HALF_UP);

        BigDecimal exchangeRate = fromRate.getExchangeRate()
                .divide(toRate.getExchangeRate(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(toRate.getNominal()))
                .divide(BigDecimal.valueOf(fromRate.getNominal()), 4, RoundingMode.HALF_UP);

        ConversionResponseDto response = new ConversionResponseDto();
        response.setFromCurrency(conversionRequest.getFromCurrency());
        response.setToCurrency(conversionRequest.getToCurrency());
        response.setOriginalAmount(conversionRequest.getAmount());
        response.setConvertedAmount(convertedAmount);
        response.setExchangeRate(exchangeRate);

        return response;
    }

    @Override
    @Transactional
    public void updateRatesFromCbr() {
        try {
            logger.info("Starting currency rates update from CBR...");
            Map<String, CurrencyRate> newRates = cbrXmlParserService.getCurrentRatesFromCbr();

            for (CurrencyRate newRate : newRates.values()) {

                CurrencyRate existing = currencyRateRepository.findByCurrencyCode(newRate.getCurrencyCode()).orElse(null);

                if (existing != null) {

                    existing.setExchangeRate(newRate.getExchangeRate());
                    existing.setNominal(newRate.getNominal());
                    existing.setCurrencyName(newRate.getCurrencyName());
                    currencyRateRepository.save(existing);
                    logger.debug("Updated rate for: {}", existing.getCurrencyCode());
                } else {

                    currencyRateRepository.save(newRate);
                    logger.debug("Created new rate for: {}", newRate.getCurrencyCode());
                }
            }

            logger.info("Successfully updated currency rates from CBR");

        } catch (Exception e) {
            logger.error("Failed to update rates from CBR", e);
            throw new ExternalServiceException("Failed to update rates from CBR: " + e.getMessage());
        }
    }

    @Override
    public void fakeUpdateRates() {
        logger.info("Fake update: Currency rates update initiated (but not really updated)");
        // Просто логируем, не обновляем
    }

    private CurrencyRateDto convertToDto(CurrencyRate currencyRate) {
        CurrencyRateDto dto = new CurrencyRateDto();
        dto.setId(currencyRate.getId());
        dto.setCurrencyCode(currencyRate.getCurrencyCode());
        dto.setCurrencyName(currencyRate.getCurrencyName());
        dto.setExchangeRate(currencyRate.getExchangeRate());
        dto.setNominal(currencyRate.getNominal());
        dto.setLastUpdated(currencyRate.getLastUpdated());
        return dto;
    }

    private CurrencyRate convertToEntity(CurrencyRateDto currencyRateDto) {
        CurrencyRate currencyRate = new CurrencyRate();
        currencyRate.setCurrencyCode(currencyRateDto.getCurrencyCode());
        currencyRate.setCurrencyName(currencyRateDto.getCurrencyName());
        currencyRate.setExchangeRate(currencyRateDto.getExchangeRate());
        currencyRate.setNominal(currencyRateDto.getNominal());
        return currencyRate;
    }
}
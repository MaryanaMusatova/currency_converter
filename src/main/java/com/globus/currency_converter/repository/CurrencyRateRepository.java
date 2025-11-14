package com.globus.currency_converter.repository;

import com.globus.currency_converter.entity.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    Optional<CurrencyRate> findByCurrencyCode(String currencyCode);

    boolean existsByCurrencyCode(String currencyCode);

    @Query("SELECT cr.exchangeRate FROM CurrencyRate cr WHERE cr.currencyCode = :currencyCode")
    Optional<BigDecimal> findExchangeRateByCurrencyCode(@Param("currencyCode") String currencyCode);
}
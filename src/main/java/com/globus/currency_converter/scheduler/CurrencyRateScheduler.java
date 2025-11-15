package com.globus.currency_converter.scheduler;

import com.globus.currency_converter.service.CurrencyRateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateScheduler {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyRateScheduler.class);

    @Autowired
    private CurrencyRateService currencyRateService;

    // Фейковый шедулер
    @Scheduled(cron = "0 0 9 * * ?")
    public void fakeUpdateRates() {
        logger.info("Starting fake currency rates update...");
        currencyRateService.fakeUpdateRates();
        logger.info("Fake currency rates update completed");
    }

    // Реальный шедулер
    @Scheduled(cron = "0 0 10 * * ?")
    public void realUpdateRates() {
        logger.info("Starting real currency rates update from CBR...");
        try {
            currencyRateService.updateRatesFromCbr();
            logger.info("Real currency rates update completed successfully");
        } catch (Exception e) {
            logger.error("Real currency rates update failed", e);
        }
    }

    // Тестовый шедулер
    @Scheduled(cron = "0 */5 * * * ?")
    public void testUpdateRates() {
        logger.debug("Test scheduler: Checking currency rates update mechanism");
    }
}
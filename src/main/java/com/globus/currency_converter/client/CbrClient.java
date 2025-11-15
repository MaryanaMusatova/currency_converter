package com.globus.currency_converter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "cbrClient", url = "${cbr.url}")
public interface CbrClient {

    @GetMapping
    String getExchangeRates(@RequestParam("date_req") String date);

    @GetMapping
    String getCurrentExchangeRates();
}
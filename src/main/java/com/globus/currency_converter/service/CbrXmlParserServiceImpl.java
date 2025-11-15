package com.globus.currency_converter.service;

import com.globus.currency_converter.entity.CurrencyRate;
import com.globus.currency_converter.util.XmlParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class CbrXmlParserServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(CbrXmlParserServiceImpl.class);

    @Value("${cbr.url:https://cbr.ru/scripts/XML_daily.asp}")
    private String cbrUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private XmlParser xmlParser;

    public Map<String, CurrencyRate> getCurrentRatesFromCbr() {
        try {
            logger.info("Fetching real currency rates from CBR: {}", cbrUrl);
            String xmlResponse = restTemplate.getForObject(cbrUrl, String.class);

            if (xmlResponse != null && !xmlResponse.trim().isEmpty()) {
                logger.info("Successfully received XML from CBR");
                return parseXmlRates(xmlResponse);
            } else {
                logger.warn("Empty response from CBR, using mock data");
                return getMockRates();
            }

        } catch (Exception e) {
            logger.error("Failed to fetch rates from CBR, using mock data. Error: {}", e.getMessage());
            return getMockRates();
        }
    }

    public Map<String, CurrencyRate> parseXmlRates(String xml) {
        Map<String, CurrencyRate> rates = new HashMap<>();

        try {
            Document document = xmlParser.parseXml(xml);
            NodeList valuteNodes = document.getElementsByTagName("Valute");

            for (int i = 0; i < valuteNodes.getLength(); i++) {
                Element valuteElement = (Element) valuteNodes.item(i);

                String code = getTextContent(valuteElement, "CharCode");
                String name = getTextContent(valuteElement, "Name");
                int nominal = Integer.parseInt(getTextContent(valuteElement, "Nominal"));
                String valueStr = getTextContent(valuteElement, "Value");


                BigDecimal value = new BigDecimal(valueStr.replace(",", "."));

                CurrencyRate rate = new CurrencyRate();
                rate.setCurrencyCode(code);
                rate.setCurrencyName(name);
                rate.setExchangeRate(value);
                rate.setNominal(nominal);

                rates.put(code, rate);
                logger.debug("Parsed currency: {} - {} (nominal: {})", code, value, nominal);
            }

            logger.info("Successfully parsed {} currencies from CBR", rates.size());

        } catch (Exception e) {
            logger.error("Error parsing XML from CBR", e);
            throw new RuntimeException("Failed to parse XML from CBR", e);
        }

        return rates;
    }

    private String getTextContent(Element element, String tagName) {
        try {
            return element.getElementsByTagName(tagName).item(0).getTextContent();
        } catch (Exception e) {
            logger.warn("Failed to get {} from XML element", tagName);
            return "";
        }
    }


    private Map<String, CurrencyRate> getMockRates() {
        Map<String, CurrencyRate> rates = new HashMap<>();


        CurrencyRate usd = new CurrencyRate();
        usd.setCurrencyCode("USD");
        usd.setCurrencyName("Доллар США");
        usd.setExchangeRate(new BigDecimal("90.5000"));
        usd.setNominal(1);
        rates.put("USD", usd);


        CurrencyRate eur = new CurrencyRate();
        eur.setCurrencyCode("EUR");
        eur.setCurrencyName("Евро");
        eur.setExchangeRate(new BigDecimal("98.2000"));
        eur.setNominal(1);
        rates.put("EUR", eur);


        CurrencyRate gbp = new CurrencyRate();
        gbp.setCurrencyCode("GBP");
        gbp.setCurrencyName("Фунт стерлингов");
        gbp.setExchangeRate(new BigDecimal("115.0000"));
        gbp.setNominal(1);
        rates.put("GBP", gbp);

        logger.info("Generated mock rates for {} currencies", rates.size());
        return rates;
    }
}
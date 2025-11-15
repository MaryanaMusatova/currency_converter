package com.globus.currency_converter.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

@Component
public class XmlParser {

    private static final Logger logger = LoggerFactory.getLogger(XmlParser.class);

    public Document parseXml(String xml) {
        try {
            logger.debug("Parsing XML response");
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));
            logger.debug("XML parsed successfully");
            return document;
        } catch (Exception e) {
            logger.error("Failed to parse XML", e);
            throw new RuntimeException("Failed to parse XML from CBR", e);
        }
    }
}
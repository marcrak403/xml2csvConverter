package com.rakit.xml2csvconverter;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Xml2CsvConverter {
    private final Map<String, Map<String, String>> rows = new HashMap<>();
    private final List<String> headers = new ArrayList<>();
    
    private Xml2CsvConverter() {
    }
    
    public static Xml2CsvConverter createXml2CsvConverter() {
        return new Xml2CsvConverter();
    }
    
    public void readXml(InputStream xmlInput) throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        XMLStreamReader reader = factory.createXMLStreamReader(xmlInput);
        
        String currentColumn = null;
        String currentId = null;
        
        while (reader.hasNext()) {
            int event = reader.next();
            
            switch (event) {
                case XMLStreamConstants.START_ELEMENT -> {
                    String element = reader.getLocalName();
                    
                    switch (element) {
                        case "items" -> {
                            currentColumn = reader.getAttributeValue(null, "name");
                            if (!headers.contains(currentColumn)) {
                                headers.add(currentColumn);
                            }
                        }
                        case "item" -> {
                            currentId = reader.getAttributeValue(null, "id");
                            rows.putIfAbsent(currentId, new HashMap<>());
                        }
                        case null, default -> {
                        }
                    }
                }
                case XMLStreamConstants.CHARACTERS -> {
                    if (currentColumn != null && currentId != null) {
                        String text = reader.getText().trim();
                        if (!text.isEmpty()) {
                            rows.get(currentId).put(currentColumn, text);
                        }
                    }
                }
            }
        }
        reader.close();
    }
    
    public void writeCsv(OutputStreamWriter csvOutput) {
        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setHeader(headers.toArray(String[]::new))
                .get();
        
        try (CSVPrinter printer = new CSVPrinter(csvOutput, csvFormat)) {
            for (Map<String, String> row : rows.values()) {
                List<String> values = new ArrayList<>();
                for (String header : headers)
                    values.add(row.getOrDefault(header, ""));
                printer.printRecord(values);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
}

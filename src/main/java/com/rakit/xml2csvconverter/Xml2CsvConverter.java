package com.rakit.xml2csvconverter;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class Xml2CsvConverter {

    public void convert(InputStream xmlInput, Writer csvOutput) throws XMLStreamException, IOException {
        Map<String, Map<String, String>> rows = new LinkedHashMap<>();
        List<String> headers = new ArrayList<>();

        readXml(xmlInput, rows, headers);
        writeCsv(csvOutput, rows, headers);
    }

    private void readXml(InputStream xmlInput, Map<String, Map<String, String>> rows, List<String> headers) throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        XMLStreamReader reader = factory.createXMLStreamReader(xmlInput);

        try {
            String currentColumn = null;
            String currentId = null;

            while (reader.hasNext()) {
                int event = reader.next();

                switch (event) {
                    case XMLStreamConstants.START_ELEMENT -> {
                        String element = reader.getLocalName();
                        if ("items".equals(element)) {
                            currentColumn = reader.getAttributeValue(null, "name");
                            if (currentColumn != null && !headers.contains(currentColumn)) {
                                headers.add(currentColumn);
                            }
                        } else if ("item".equals(element)) {
                            currentId = reader.getAttributeValue(null, "id");
                            if (currentId != null) {
                                rows.putIfAbsent(currentId, new HashMap<>());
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
                    case XMLStreamConstants.END_ELEMENT -> {
                        String element = reader.getLocalName();
                        if ("items".equals(element)) {
                            currentColumn = null;
                        } else if ("item".equals(element)) {
                            currentId = null;
                        }
                    }
                }
            }
        } finally {
            reader.close();
        }
    }

    private void writeCsv(Writer csvOutput, Map<String, Map<String, String>> rows, List<String> headers) throws IOException {
        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader(headers.toArray(new String[0]))
                .get();

        try (CSVPrinter printer = new CSVPrinter(csvOutput, csvFormat)) {
            for (Map<String, String> row : rows.values()) {
                List<String> values = new ArrayList<>();
                for (String header : headers) {
                    values.add(row.getOrDefault(header, ""));
                }
                printer.printRecord(values);
            }
        }
    }
}
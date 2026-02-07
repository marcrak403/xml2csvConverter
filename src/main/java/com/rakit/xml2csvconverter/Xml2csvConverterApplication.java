package com.rakit.xml2csvconverter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.xml.stream.XMLStreamException;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;

@SpringBootApplication
public class Xml2csvConverterApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(Xml2csvConverterApplication.class, args);
        
        Xml2CsvConverter converter = Xml2CsvConverter.createXml2CsvConverter();
        
        try (InputStream inputXmlStream = new FileInputStream("input.xml")) {
            converter.readXml(inputXmlStream);
        } catch (IOException | XMLStreamException e) {
            throw new RuntimeException(e);
        }
        
        try (OutputStreamWriter outputCsvStream = new FileWriter("output.csv")) {
            converter.writeCsv(outputCsvStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
}

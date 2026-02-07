package com.rakit.xml2csvconverter;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.Writer;

@SpringBootApplication
public class Xml2csvConverterApplication implements CommandLineRunner {

    private final Xml2CsvConverter converter;

    public Xml2csvConverterApplication(Xml2CsvConverter converter) {
        this.converter = converter;
    }

    public static void main(String[] args) {
        SpringApplication.run(Xml2csvConverterApplication.class, args);
    }

    @Override
    public void run(String... args) {
        String inputFileName = "input.xml";
        String outputFileName = "output.csv";

        if (args.length >= 2) {
            inputFileName = args[0];
            outputFileName = args[1];
        }

        try (InputStream inputXmlStream = new FileInputStream(inputFileName);
             Writer outputCsvWriter = new FileWriter(outputFileName)) {
            converter.convert(inputXmlStream, outputCsvWriter);
            System.out.println("Conversion completed successfully: " + inputFileName + " -> " + outputFileName);
        } catch (Exception e) {
            System.err.println("Error during conversion: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
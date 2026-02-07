package com.rakit.xml2csvconverter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class Xml2csvConverterApplicationTests {

    @Autowired
    private Xml2CsvConverter converter;

    @Test
    public void testConverter() throws Exception {
        String xml = """
                <root>
                    <items name="name">
                        <item id="1">ABC</item>
                        <item id="2">DEF</item>
                        <item id="3">XYZ</item>
                    </items>
                    <items name="amount">
                        <item id="1">12</item>
                        <item id="2">34</item>
                        <item id="3">56</item>
                    </items>
                </root>
                """;
        
        var inputStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        var writer = new StringWriter();

        converter.convert(inputStream, writer);

        String expectedCsv = """
                name,amount\r
                ABC,12\r
                DEF,34\r
                XYZ,56\r
                """;
        
        // Note: CSVPrinter might use \r\n on Windows or \n depending on settings. 
        // Apache Commons CSV DEFAULT format uses \r\n.
        assertEquals(expectedCsv, writer.toString());
    }
}
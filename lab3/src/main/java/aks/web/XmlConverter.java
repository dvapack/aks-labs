package aks.web;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.stereotype.Component;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;

@Component
public class XmlConverter extends MappingJackson2XmlHttpMessageConverter {
    @Override
    protected void writePrefix(JsonGenerator generator, Object value) throws IOException {
        ToXmlGenerator xml = (ToXmlGenerator) generator;
        try {
            xml.getStaxWriter().writeProcessingInstruction("xml-stylesheet",
                    "type=\"text/xsl\" href=\"/stock.xsl\"");
        } catch (XMLStreamException e) {
            throw new IOException(e);
        }
    }
}

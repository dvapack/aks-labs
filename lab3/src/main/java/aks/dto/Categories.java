package aks.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

@JacksonXmlRootElement(localName = "categories")
public record Categories(@JacksonXmlElementWrapper(useWrapping = false) List<CategoryView> category) {}

package hu.bme.fastfashion.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class CategoryDto {
    private String code;
    private String label;
    private List<OptionDto> subcategories;
}
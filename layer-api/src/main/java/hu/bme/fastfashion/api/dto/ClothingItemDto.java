package hu.bme.fastfashion.api.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ClothingItemDto {
    private String uuid;
    private String category;
    private String subcategory;
    private String color;
    private String brand;
    private LocalDate purchaseDate;
    private String material;
    private String pattern;
    private String style;
    private String imageUuid;
    private boolean trendy;
}

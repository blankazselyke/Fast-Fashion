package hu.bme.fastfashion.api.dto;

import hu.bme.fastfashion.data.entity.enums.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO representing a Trend for API layer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendDto {

    private LocalDate trendStart;
    private LocalDate trendEnd;

    private Color color;
    private String pattern;
    private String material;

    private String womenColorLink;
    private String womenPatternLink;
    private String womenMaterialLink;

    private String menColorLink;
    private String menPatternLink;
    private String menMaterialLink;
}
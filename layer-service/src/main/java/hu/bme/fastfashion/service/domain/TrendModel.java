package hu.bme.fastfashion.service.domain;

import hu.bme.fastfashion.data.entity.enums.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Domain model representing a Trend.
 * Mirrors fields from the data-layer Trend entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendModel {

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
package hu.bme.fastfashion.service.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClothingTrendModel {
    private String clothingItemUuid;

    private boolean trendy;

    private boolean colorMatches;
    private boolean patternMatches;
    private boolean materialMatches;

    private String itemColor;
    private String trendColor;

    private String itemPattern;
    private String trendPattern;

    private String itemMaterial;
    private String trendMaterial;
}

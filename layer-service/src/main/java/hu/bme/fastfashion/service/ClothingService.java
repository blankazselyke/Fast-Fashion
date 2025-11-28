package hu.bme.fastfashion.service;

import hu.bme.fastfashion.data.entity.Trend;
import hu.bme.fastfashion.service.domain.ClothingItemModel;
import hu.bme.fastfashion.service.domain.ClothingTrendModel;

import java.util.List;

public interface ClothingService {

    ClothingItemModel createClothingItem(ClothingItemModel item, String userUuid);

    List<ClothingItemModel> getAllClothes(String userUuid);

    ClothingItemModel getClothingItem(String clothingUuid, String userUuid);

    ClothingItemModel updateClothingItem(String clothingUuid, ClothingItemModel request, String userUuid);

    void deleteClothingItem(String clothingUuid, String userUuid);

    List<ClothingItemModel> searchClothes(
            String category,
            String subcategory,
            String color,
            String brand,
            String style,
            String material,
            String pattern,
            Boolean isTrendy,
            String sortBy,
            String sortOrder,
            String userUuid
    );

    List<ClothingTrendModel> compareWardrobeWithCurrentTrend(String userUuid);
}

package hu.bme.fastfashion.data.repository;

import hu.bme.fastfashion.data.entity.ClothingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClothingItemRepository extends JpaRepository<ClothingItem, Long>, QueryByExampleExecutor<ClothingItem> {

    List<ClothingItem> findByUserUuid(String uuid);

    Optional<ClothingItem> findByUuid(String uuid);
}

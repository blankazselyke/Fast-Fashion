package hu.bme.fastfashion.data.entity;

import hu.bme.fastfashion.data.entity.enums.Color;
import hu.bme.fastfashion.data.entity.enums.MainCategory;
import hu.bme.fastfashion.data.entity.enums.Style;
import hu.bme.fastfashion.data.entity.enums.SubCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "clothing_items")
@Getter
@Setter
public class ClothingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String uuid;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MainCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubCategory subcategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Color color;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private LocalDate purchaseDate;

    @Column(nullable = false)
    private String material;

    @Column(nullable = false)
    private String pattern;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Style style;

    private String imageUuid;

    @Column(nullable = false)
    private Boolean trendy = false;

    @PrePersist
    public void generateUuid() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID().toString();
        }
    }
}

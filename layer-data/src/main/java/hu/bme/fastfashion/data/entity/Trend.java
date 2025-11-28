package hu.bme.fastfashion.data.entity;

import hu.bme.fastfashion.data.entity.enums.Color;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "trends")
@Getter
@Setter
public class Trend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate trendStart;

    @Column(nullable = false)
    private LocalDate trendEnd;

    // 1 trend szín
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Color color;

    // 1 trend minta
    @Column(nullable = false)
    private String pattern;

    // 1 trend anyag
    @Column(nullable = false)
    private String material;

    // Női linkek
    @Column(columnDefinition = "text")
    private String womenColorLink;

    @Column(columnDefinition = "text")
    private String womenPatternLink;

    @Column(columnDefinition = "text")
    private String womenMaterialLink;

    // Férfi linkek
    @Column(columnDefinition = "text")
    private String menColorLink;

    @Column(columnDefinition = "text")
    private String menPatternLink;

    @Column(columnDefinition = "text")
    private String menMaterialLink;
}

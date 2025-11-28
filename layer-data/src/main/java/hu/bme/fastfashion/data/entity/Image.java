package hu.bme.fastfashion.data.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "images")
@Getter
@Setter
public class Image {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String uuid;

    @Column(nullable = false)
    private String path;

    @JoinColumn(name = "owner_id", nullable = false)
    @ManyToOne
    private User owner;

    @Column(nullable = false)
    private LocalDateTime created;


}

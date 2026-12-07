package com.pragma.plazoleta.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "platos")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DishEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre", nullable = false)
    private String name;
    @Column(name = "descripcion", nullable = false)
    private String description;
    @Column(name = "precio", nullable = false)
    private Long price;
    @Column(name = "url_imagen", nullable = false)
    private String urlImage;
    @Column(name = "activo", nullable = false)
    private Boolean active;

    @Column(name = "id_restaurante", nullable = false)
    private Long restaurantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoryEntity category;
}

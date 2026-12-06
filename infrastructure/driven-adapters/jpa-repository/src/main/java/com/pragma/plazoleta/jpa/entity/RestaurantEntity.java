package com.pragma.plazoleta.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "restaurantes")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RestaurantEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre", nullable = false)
    private String firstName;
    @Column(name = "direccion", nullable = false)
    private String address;
    @Column(name = "id_propietario", nullable = false)
    private Long ownerId;
    @Column(name = "telefono", nullable = false)
    private String cellphone;
    @Column(name = "urlLogo", nullable = false)
    private String urlLogo;
    @Column(name = "nit", nullable = false)
    private String nit;
}

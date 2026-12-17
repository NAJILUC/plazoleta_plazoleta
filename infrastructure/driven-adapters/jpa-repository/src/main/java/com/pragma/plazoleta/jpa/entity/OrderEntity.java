package com.pragma.plazoleta.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_cliente", nullable = false)
    private Long clientId;
    @Column(name = "fecha", nullable = false)
    private LocalDateTime date;
    @Column(name = "estado", nullable = false)
    private String status;
    @Column(name = "id_chef")
    private Long chefId;
    @Column(name = "id_restaurante", nullable = false)
    private Long restaurantId;
    @Column(name = "pin")
    private String pin;
}

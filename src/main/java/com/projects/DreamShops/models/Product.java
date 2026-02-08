package com.projects.DreamShops.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(
        name = "product"
)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String brand;

    private BigDecimal price;

    private int inventory;

    private String description;



    @OneToMany(
            mappedBy = "product",// this tells which side of the relationship owns the foreign key
            cascade = CascadeType.ALL,/*if a product is deleted from the database, then the images associated with it is also
                                         removed from the database along with it */

            orphanRemoval = true)/* this attribute makes sure that if there is any image that is not referenced to any product
                                    in the database, then it will remove the image from the database*/
    @JsonManagedReference
    private List<Image> imageList;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "category_id")
    @JsonBackReference
    private Category category;

    public Product(String name, String brand, BigDecimal price, int inventory, String description, Category category) {
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.inventory = inventory;
        this.description = description;
        this.category = category;
    }


}

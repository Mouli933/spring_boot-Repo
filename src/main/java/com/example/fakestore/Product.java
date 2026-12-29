package com.example.fakestore;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true)
    public Long fakeStoreId;
    @Column(nullable = false, length = 200)
    public String title;
    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal price;
    @Column(nullable = false, length = 4000)
    public String description;
    @Column(nullable = false, length = 100)
    public String category;
    @Column(nullable = false, length = 1000)
    public String image;
    @Embedded
    public Rating rating;
    @Embeddable
    public static class Rating {
        @Column(name = "rating_rate", precision = 3, scale = 2)
        public BigDecimal rate;
        @Column(name = "rating_count")
        public Integer count;
    }
}

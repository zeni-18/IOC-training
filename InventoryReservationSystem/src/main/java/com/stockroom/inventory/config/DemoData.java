package com.stockroom.inventory.config;

import com.stockroom.inventory.model.Product;
import com.stockroom.inventory.model.Reservation;
import com.stockroom.inventory.repository.ProductRepository;
import com.stockroom.inventory.repository.ReservationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DemoData {
    @Bean
    CommandLineRunner seedDemoData(ProductRepository products, ReservationRepository reservations) {
        return args -> {
            if (products.count() > 0) {
                return;
            }
            Product deskLamp = products.save(new Product("LMP-2048", "Arc desk lamp", "Lighting",
                    "Aisle 01 · Bin 04", 48, 12, new BigDecimal("84.00")));
            Product chair = products.save(new Product("FRN-1032", "Oak office chair", "Furniture",
                    "Aisle 03 · Bin 12", 8, 10, new BigDecimal("329.00")));
            Product notebook = products.save(new Product("STN-8810", "Linen notebook set", "Stationery",
                    "Aisle 05 · Bin 02", 124, 24, new BigDecimal("18.50")));
            Product mug = products.save(new Product("HME-4412", "Stoneware coffee mug", "Home",
                    "Aisle 02 · Bin 08", 36, 10, new BigDecimal("24.00")));
            Product headphones = products.save(new Product("TEC-7621", "Studio headphones", "Electronics",
                    "Aisle 06 · Bin 01", 21, 8, new BigDecimal("149.00")));
            reservations.save(new Reservation(deskLamp, "ORD-7824", 6));
            reservations.save(new Reservation(chair, "ORD-7822", 3));
            reservations.save(new Reservation(notebook, "ORD-7819", 12));
            reservations.save(new Reservation(mug, "ORD-7816", 4));
            reservations.save(new Reservation(headphones, "ORD-7812", 2));
        };
    }
}

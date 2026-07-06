package com.cowboy.bloom.bloomfilter.entity;

import jakarta.persistence.Entity;
import lombok.Data;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
@Data
public class Voucher {
    @Id
    private String code;   // e.g., "SUMMER2026"
    private double discount;
    private LocalDate expiry;
    // constructors, getters, setters...
}
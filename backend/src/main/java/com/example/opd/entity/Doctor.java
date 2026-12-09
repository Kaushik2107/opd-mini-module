package com.example.opd.entity;

import jakarta.persistence.*;

// Stores a doctor used by the appointment dropdown.
@Entity
public class Doctor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // Returns the doctor ID.
    public Long getId() { return id; }
    // Returns the display name.
    public String getName() { return name; }
    // Sets the display name.
    public void setName(String name) { this.name = name; }
}

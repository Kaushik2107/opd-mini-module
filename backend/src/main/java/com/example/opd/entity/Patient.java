package com.example.opd.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

// Stores one patient in the database.
@Entity
public class Patient {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max = 100)
    private String name;
    @NotBlank @Pattern(regexp = "Male|Female|Other")
    private String gender;
    @NotNull @Min(0) @Max(130)
    private Integer age;
    @NotBlank @Pattern(regexp = "[0-9]{10}", message = "Phone must contain 10 digits")
    private String phone;

    // Returns id.
    public Long getId() { return id; }
    // Sets id.
    public void setId(Long id) { this.id = id; }

    // Returns name.
    public String getName() { return name; }
    // Sets name.
    public void setName(String name) { this.name = name; }

    // Returns gender.
    public String getGender() { return gender; }
    // Sets gender.
    public void setGender(String gender) { this.gender = gender; }

    // Returns age.
    public Integer getAge() { return age; }
    // Sets age.
    public void setAge(Integer age) { this.age = age; }

    // Returns phone.
    public String getPhone() { return phone; }
    // Sets phone.
    public void setPhone(String phone) { this.phone = phone; }
}

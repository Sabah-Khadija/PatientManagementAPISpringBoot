package com.patientmanagment.patientservice.Model;

import com.patientmanagment.patientservice.dto.validators.CreatePatientValidationGroup;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Setter
@Getter
@Table(name = "patient")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private UUID id;

    @NotNull
    @Column(name = "NAME")
    private String name;

    @NotNull
    @Email
    @Column(name = "EMAIL",unique = true)
    private String email;
    @NotNull
    @Column(name = "ADDRESS")
    private String address;
    @NotNull
    @Column(name = "DATE_OF_BIRTH")
    private LocalDate dateOfBirth;

    @NotNull(groups = CreatePatientValidationGroup.class)
    @Column(name = "REGISTERED_DATE")
    private LocalDate registeredDate;

}

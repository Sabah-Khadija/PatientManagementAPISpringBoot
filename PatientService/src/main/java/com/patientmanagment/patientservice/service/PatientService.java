package com.patientmanagment.patientservice.service;

import com.patientmanagment.patientservice.Model.Patient;
import com.patientmanagment.patientservice.dto.PatientRequestDTO;
import com.patientmanagment.patientservice.dto.PatientResponseDTO;
import com.patientmanagment.patientservice.exception.EmailAlreadyExistsException;
import com.patientmanagment.patientservice.exception.PatientNotFoundException;
import com.patientmanagment.patientservice.grpc.BillingServiceGrpcClient;
import com.patientmanagment.patientservice.mapper.PatientMapper;
import com.patientmanagment.patientservice.repository.PatientRepository;
import lombok.Getter;
import lombok.Setter;
import com.patientmanagment.patientservice.kafka.KafkaProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Getter
@Setter
public class PatientService {
@Autowired
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

@Autowired
    public PatientService(PatientRepository patientRepository,
                          BillingServiceGrpcClient billingServiceGrpcClient,
                          KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

public List<PatientResponseDTO> getPatients () {
  List<Patient> patients = patientRepository.findAll();
  List<PatientResponseDTO> patientResponsesDTOs = patients.stream()
          .map(patient -> PatientMapper.toDTO(patient)).toList();
  return patientResponsesDTOs;
}

public PatientResponseDTO createPatient (PatientRequestDTO patientRequestDTO) {
    if (!patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
        Patient newPatient = patientRepository.save(
                PatientMapper.toModel(patientRequestDTO));
        billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(), newPatient.getName(), newPatient.getEmail());

        kafkaProducer.sendEvent(newPatient);

        return PatientMapper.toDTO(newPatient);
    } else {
        throw new EmailAlreadyExistsException("A patient with this email" + "already exists" + patientRequestDTO.getEmail());
    }
}

public PatientResponseDTO updatePatient (UUID id , PatientRequestDTO patientRequestDTO) {

    Patient patient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("Patient not found with ID " + id));

    if (!patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),id)) {
        Patient newPatient = patientRepository.save(
                PatientMapper.toModel(patientRequestDTO));
        return PatientMapper.toDTO(newPatient);
    }
    patient.setName(patientRequestDTO.getName());
    patient.setAddress(patientRequestDTO.getAddress());
    patient.setEmail(patientRequestDTO.getEmail());
    patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
    Patient updatedPatient = patientRepository.save(patient);
    return PatientMapper.toDTO(updatedPatient);
}

    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
}

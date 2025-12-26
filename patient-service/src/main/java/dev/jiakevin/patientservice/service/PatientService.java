package dev.jiakevin.patientservice.service;

import dev.jiakevin.patientservice.dto.PatientRequestDTO;
import dev.jiakevin.patientservice.dto.PatientResponseDTO;
import dev.jiakevin.patientservice.exception.EmailAlreadyExistsException;
import dev.jiakevin.patientservice.exception.PatientNotFoundException;
import dev.jiakevin.patientservice.grpc.BillingServiceGrpcClient;
import dev.jiakevin.patientservice.kafka.KafkaProducer;
import dev.jiakevin.patientservice.mapper.PatientMapper;
import dev.jiakevin.patientservice.model.Patient;
import dev.jiakevin.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Patient Service
 *
 * @author jiakevin
 * @since 2025-10-19 05:11
 */
@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    public PatientResponseDTO getPatient(UUID uuid) {
        Patient patient = patientRepository.findById(uuid).orElseThrow(() -> new PatientNotFoundException("Patient not found"));
        return PatientMapper.toDTO(patient);
    }

    public List<PatientResponseDTO> getPatients() {
        List<Patient> patients = patientRepository.findAll();

        return patients.stream()
                .map(PatientMapper::toDTO)
                .toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("A patient with this Email already exists => " + patientRequestDTO.getEmail());
        }
        Patient newPatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));
        billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(), newPatient.getName(), newPatient.getEmail());
        kafkaProducer.sendEvent(newPatient);
        return PatientMapper.toDTO(newPatient);
    }

    public PatientResponseDTO updatePatient(UUID uuid, PatientRequestDTO patientRequestDTO) {
        Patient patient = patientRepository.findById(uuid).orElseThrow(() -> new PatientNotFoundException("Patient not found"));

        if (patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(), uuid)) {
            throw new EmailAlreadyExistsException(
                    "A patient with this email already exists => " + patientRequestDTO.getEmail());
        }

        patient.setName(patientRequestDTO.getName());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        patientRepository.save(patient);
        return PatientMapper.toDTO(patient);
    }

    public void deletePatient(UUID uuid) {
        patientRepository.deleteById(uuid);
    }
}

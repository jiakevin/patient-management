package dev.jiakevin.patientservice.mapper;

import dev.jiakevin.patientservice.dto.PatientRequestDTO;
import dev.jiakevin.patientservice.dto.PatientResponseDTO;
import dev.jiakevin.patientservice.model.Patient;

import java.time.LocalDate;

/**
 * Do transformation between Patient DTO and Patient Entity
 *
 * @author jiakevin
 * @since 2025-10-19 05:44
 */
public class PatientMapper {

    private PatientMapper() {
    }

    public static PatientResponseDTO toDTO(Patient patient) {
        PatientResponseDTO patientResponseDTO = new PatientResponseDTO();
        patientResponseDTO.setId(patient.getId().toString());
        patientResponseDTO.setName(patient.getName());
        patientResponseDTO.setEmail(patient.getEmail());
        patientResponseDTO.setAddress(patient.getAddress());
        patientResponseDTO.setDateOfBirth(patient.getDateOfBirth().toString());
        return patientResponseDTO;
    }

    public static Patient toModel(PatientRequestDTO patientRequestDTO) {
        Patient patient = new Patient();
        patient.setName(patientRequestDTO.getName());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        patient.setRegisteredDate(LocalDate.parse(patientRequestDTO.getRegisteredDate()));
        return patient;
    }
}

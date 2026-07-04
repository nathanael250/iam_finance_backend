package org.example.iam_charity_backend.borrowers.mapper;

import org.example.iam_charity_backend.borrowers.dto.response.BorrowerResponse;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.springframework.stereotype.Component;

@Component
public class BorrowerMapper {

    public BorrowerResponse toResponse(Borrower borrower) {
        BorrowerResponse response = new BorrowerResponse();
        response.setId(borrower.getId());
        response.setBranchId(borrower.getBranch().getId());
        response.setBranchName(borrower.getBranch().getName());
        response.setClientNumber(borrower.getClientNumber());
        response.setTitle(borrower.getTitle());
        response.setFirstName(borrower.getFirstName());
        response.setMiddleName(borrower.getMiddleName());
        response.setLastName(borrower.getLastName());
        response.setBorrowerPhoto(borrower.getBorrowerPhoto());
        response.setGender(borrower.getGender());
        response.setMaritalStatus(borrower.getMaritalStatus());
        response.setDateOfBirth(borrower.getDateOfBirth());
        response.setIdentificationNumber(borrower.getIdentificationNumber());
        response.setMobile(borrower.getMobile());
        response.setTelephone(borrower.getTelephone());
        response.setEmail(borrower.getEmail());
        response.setAddress(borrower.getAddress());
        response.setCity(borrower.getCity());
        response.setProvinceState(borrower.getProvinceState());
        response.setCountry(borrower.getCountry());
        response.setZipcode(borrower.getZipcode());
        response.setBusinessName(borrower.getBusinessName());
        response.setWorkingStatus(borrower.getWorkingStatus());
        response.setOccupation(borrower.getOccupation());
        response.setMonthlyIncome(borrower.getMonthlyIncome());
        response.setEmployerName(borrower.getEmployerName());
        response.setEmployerAddress(borrower.getEmployerAddress());
        response.setDescription(borrower.getDescription());
        response.setStatus(borrower.getStatus());
        if (borrower.getAssignedOfficer() != null) {
            response.setAssignedOfficerId(borrower.getAssignedOfficer().getId());
            response.setAssignedOfficerName(borrower.getAssignedOfficer().getName());
        }
        if (borrower.getCreatedBy() != null) {
            response.setCreatedById(borrower.getCreatedBy().getId());
            response.setCreatedByName(borrower.getCreatedBy().getName());
        }
        response.setCreatedAt(borrower.getCreatedAt());
        response.setUpdatedAt(borrower.getUpdatedAt());
        return response;
    }
}

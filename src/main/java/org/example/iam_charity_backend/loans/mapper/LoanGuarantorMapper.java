package org.example.iam_charity_backend.loans.mapper;

import org.example.iam_charity_backend.loans.dto.response.CollectionNoteResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanGuarantorResponse;
import org.example.iam_charity_backend.loans.entity.CollectionNote;
import org.example.iam_charity_backend.loans.entity.LoanGuarantor;
import org.springframework.stereotype.Component;

@Component
public class LoanGuarantorMapper {

    public LoanGuarantorResponse toResponse(LoanGuarantor guarantor) {
        LoanGuarantorResponse response = new LoanGuarantorResponse();
        response.setId(guarantor.getId());
        response.setLoanId(guarantor.getLoan().getId());
        response.setLoanNumber(guarantor.getLoan().getLoanNumber());
        response.setCountry(guarantor.getCountry());
        response.setFirstName(guarantor.getFirstName());
        response.setLastName(guarantor.getLastName());
        response.setNationalId(guarantor.getNationalId());
        response.setPhone(guarantor.getPhone());
        response.setEmail(guarantor.getEmail());
        response.setAddress(guarantor.getAddress());
        response.setOccupation(guarantor.getOccupation());
        response.setEmployerName(guarantor.getEmployerName());
        response.setRelationshipToBorrower(guarantor.getRelationshipToBorrower());
        response.setStatus(guarantor.getStatus());
        response.setPhoto(guarantor.getPhoto());
        response.setDescription(guarantor.getDescription());
        response.setFile(guarantor.getFile());
        response.setCreatedAt(guarantor.getCreatedAt());
        response.setUpdatedAt(guarantor.getUpdatedAt());
        return response;
    }

    public CollectionNoteResponse toNoteResponse(CollectionNote note) {
        CollectionNoteResponse response = new CollectionNoteResponse();
        response.setId(note.getId());
        response.setLoanId(note.getLoan().getId());
        response.setLoanNumber(note.getLoan().getLoanNumber());
        response.setNote(note.getNote());
        response.setFollowUpDate(note.getFollowUpDate());
        response.setCreatedById(note.getCreatedBy().getId());
        response.setCreatedByName(note.getCreatedBy().getName());
        response.setCreatedAt(note.getCreatedAt());
        response.setUpdatedAt(note.getUpdatedAt());
        return response;
    }
}

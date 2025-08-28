package com.example.demo.services;

import com.example.demo.models.JobOffer;
import com.example.demo.models.UserApp;
import com.example.demo.repositories.JobOfferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobOfferService {

    @Autowired
    private JobOfferRepository jobOfferRepository;

    public List<JobOffer> getAllJobOffers() {
        return jobOfferRepository.findAllOrderByCreatedAtDesc();
    }

    public Optional<JobOffer> getJobOfferById(Integer id) {
        return jobOfferRepository.findById(id);
    }

    public JobOffer createJobOffer(JobOffer jobOffer, UserApp createdBy) {
        if (jobOffer.getTitle() == null || jobOffer.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre de l'offre est obligatoire");
        }
        if (jobOffer.getCompany() == null || jobOffer.getCompany().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'entreprise est obligatoire");
        }

        jobOffer.setCreatedBy(createdBy);
        return jobOfferRepository.save(jobOffer);
    }

    public void deleteJobOffer(Integer id, UserApp currentUser) {
        Optional<JobOffer> jobOfferOpt = jobOfferRepository.findById(id);
        if (jobOfferOpt.isEmpty()) {
            throw new RuntimeException("Offre d'emploi non trouvée avec l'ID : " + id);
        }

        JobOffer jobOffer = jobOfferOpt.get();

        boolean isOwner = jobOffer.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Vous n'avez pas le droit de supprimer cette offre d'emploi");
        }

        jobOfferRepository.deleteById(id);
    }

    public List<JobOffer> getJobOffersByUser(UserApp user) {
        return jobOfferRepository.findByCreatedBy(user);
    }

    public List<JobOffer> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return getAllJobOffers();
        }
        return jobOfferRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    public List<JobOffer> searchByCompany(String company) {
        if (company == null || company.trim().isEmpty()) {
            return getAllJobOffers();
        }
        return jobOfferRepository.findByCompanyContainingIgnoreCase(company.trim());
    }

    public List<JobOffer> searchByLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            return getAllJobOffers();
        }
        return jobOfferRepository.findByLocationContainingIgnoreCase(location.trim());
    }
}
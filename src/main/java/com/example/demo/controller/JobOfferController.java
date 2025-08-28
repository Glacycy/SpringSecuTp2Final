package com.example.demo.controller;

import com.example.demo.models.JobOffer;
import com.example.demo.models.UserApp;
import com.example.demo.services.JobOfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/jobs")
public class JobOfferController {

    @Autowired
    private JobOfferService jobOfferService;

    @GetMapping
    public ResponseEntity<List<JobOffer>> getAllJobOffers() {
        List<JobOffer> jobOffers = jobOfferService.getAllJobOffers();
        return ResponseEntity.ok(jobOffers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobOffer> getJobOfferById(@PathVariable Integer id) {
        Optional<JobOffer> jobOffer = jobOfferService.getJobOfferById(id);
        return jobOffer.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createJobOffer(@RequestBody JobOffer jobOffer) {
        try {
            UserApp currentUser = getCurrentAuthenticatedUser();

            JobOffer createdJobOffer = jobOfferService.createJobOffer(jobOffer, currentUser);

            return ResponseEntity.status(HttpStatus.CREATED).body(createdJobOffer);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Erreur de validation : " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la création de l'offre : " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJobOffer(@PathVariable Integer id) {
        try {
            UserApp currentUser = getCurrentAuthenticatedUser();

            jobOfferService.deleteJobOffer(id, currentUser);

            return ResponseEntity.ok("Offre d'emploi supprimée avec succès");

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Accès refusé : " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    @GetMapping("/my-offers")
    public ResponseEntity<List<JobOffer>> getMyJobOffers() {
        try {
            UserApp currentUser = getCurrentAuthenticatedUser();
            List<JobOffer> myOffers = jobOfferService.getJobOffersByUser(currentUser);
            return ResponseEntity.ok(myOffers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/title")
    public ResponseEntity<List<JobOffer>> searchByTitle(@RequestParam("q") String query) {
        List<JobOffer> results = jobOfferService.searchByTitle(query);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search/company")
    public ResponseEntity<List<JobOffer>> searchByCompany(@RequestParam("q") String query) {
        List<JobOffer> results = jobOfferService.searchByCompany(query);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search/location")
    public ResponseEntity<List<JobOffer>> searchByLocation(@RequestParam("q") String query) {
        List<JobOffer> results = jobOfferService.searchByLocation(query);
        return ResponseEntity.ok(results);
    }

    private UserApp getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserApp)) {
            throw new RuntimeException("Principal de sécurité invalide");
        }

        return (UserApp) principal;
    }
}
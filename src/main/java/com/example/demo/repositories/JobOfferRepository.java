package com.example.demo.repositories;

import com.example.demo.models.JobOffer;
import com.example.demo.models.UserApp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobOfferRepository extends JpaRepository<JobOffer, Integer> {

    List<JobOffer> findByCreatedBy(UserApp createdBy);

    Optional<JobOffer> findByIdAndCreatedBy(Integer id, UserApp createdBy);

    @Query("SELECT j FROM JobOffer j WHERE LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%')) ORDER BY j.createdAt DESC")
    List<JobOffer> findByTitleContainingIgnoreCase(@Param("title") String title);

    @Query("SELECT j FROM JobOffer j WHERE LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%')) ORDER BY j.createdAt DESC")
    List<JobOffer> findByCompanyContainingIgnoreCase(@Param("company") String company);

    @Query("SELECT j FROM JobOffer j WHERE LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')) ORDER BY j.createdAt DESC")
    List<JobOffer> findByLocationContainingIgnoreCase(@Param("location") String location);

    @Query("SELECT j FROM JobOffer j ORDER BY j.createdAt DESC")
    List<JobOffer> findAllOrderByCreatedAtDesc();
}
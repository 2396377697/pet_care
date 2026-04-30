package com.petcare.repository;

import com.petcare.entity.PetProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetProfileRepository extends JpaRepository<PetProfile, Long> {

    List<PetProfile> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}

package com.universite.gestion.repository;

import com.universite.gestion.model.Formation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    Optional<Formation> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<Formation> findByIntituleContainingIgnoreCaseOrderByIntituleAsc(String intitule);
}

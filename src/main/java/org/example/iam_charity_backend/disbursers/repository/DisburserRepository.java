package org.example.iam_charity_backend.disbursers.repository;

import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisburserRepository extends JpaRepository<Disburser, Long> {
}

package com.saranga.repo;

import com.saranga.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IBusinessRepo extends JpaRepository<Business, Integer> {
}

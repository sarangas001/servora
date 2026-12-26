package com.saranga.repo;

import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.entity.Employee;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface IEmployeeRepo extends JpaRepository<Employee, Integer> {
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.branchList WHERE e.user.id = :userId")
    Optional<Employee> findByUserIdWithBranches(@Param("userId") Integer userId);



    boolean existsByUserId(@NotNull Integer integer);
}

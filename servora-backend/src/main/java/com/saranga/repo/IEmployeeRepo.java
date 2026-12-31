package com.saranga.repo;

import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.dto.employeeDto.EmployeeFullDetailsDto;
import com.saranga.dto.employeeDto.EmployeeResponseDto;
import com.saranga.entity.Employee;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface IEmployeeRepo extends JpaRepository<Employee, Integer> {
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.branchList WHERE e.user.id = :userId")
    Optional<Employee> findByUserIdWithBranches(@Param("userId") Integer userId);



    boolean existsByUserId(@NotNull Integer integer);

    @Query(value = "SELECT new com.saranga.dto.employeeDto.EmployeeFullDetailsDto( " +
            "br.id, br.name, br.address, b.id, b.name, b.description ) " +
            "FROM Employee e JOIN e.branchList br JOIN br.business b WHERE e.id =:id")
    List<EmployeeFullDetailsDto> fetchAllById(@Param("id") Integer id);

    boolean existsByIdAndUser_Id(Integer id, Integer userId);

    @Query(value = "SELECT new com.saranga.dto.employeeDto.EmployeeFullDetailsDto( " +
            "br.id, br.name, br.address, b.id, b.name, b.description ) " +
            "FROM Employee e JOIN e.branchList br JOIN br.business b " +
            "WHERE e.id = :id AND b.user.id = :ownerId")
    List<EmployeeFullDetailsDto> fetchAllByIdAndOwnerId(@Param("id") Integer id, @Param("ownerId") Integer ownerId);

    @Query(value = "SELECT new com.saranga.dto.employeeDto.EmployeeResponseDto( " +
            "e.id, CONCAT(u.firstName, ' ', u.lastName), u.profileImageName, u.profileImageType, u.profileData )" +
            " FROM Employee e JOIN e.user u JOIN e.branchList br WHERE br.id =:branchId")
    Page<EmployeeResponseDto> fetchAllByBranchId(Integer branchId, Pageable pageable);
}

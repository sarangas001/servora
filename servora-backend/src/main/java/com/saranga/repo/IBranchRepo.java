package com.saranga.repo;

import java.util.Optional;
import com.saranga.dto.branchDto.FlatBranchServiceDto;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.enums.Status;
import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IBranchRepo extends JpaRepository<Branch, Integer> {
    Page<Branch> findByBusiness(Business business, Pageable pageable);
    List<Branch> findAllByBusiness_Id(Integer id);

    @Query(
            value = "SELECT new com.saranga.dto.branchDto.FlatBranchServiceDto( " +
                    "b.id, b.name, s.id, s.name, s.description, s.price, " +
                    "s.duration, s.status, c.id, c.name) FROM Branch b LEFT JOIN b.serviceList s LEFT JOIN s.serviceCategory c WHERE b.business.id =:id"
    )
    List<FlatBranchServiceDto> findFlatServicesByBusiness(Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Branch b SET status =:status WHERE b.business.id =:businessId")
    void updateStatusByBusinessId(Integer businessId, Status status);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Branch b SET b.status =:status WHERE b.id =:id")
    void updateStatusById(Integer id, Status status);

    Optional<Branch> findByIdAndBusiness_id(@NotNull Integer integer, @NotNull Integer integer1);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Branch> findWithLockByIdAndBusiness_Id(Integer id, Integer businessId);

    boolean existsByIdAndBusiness_User_Id(Integer branchId, Integer ownerId);
}

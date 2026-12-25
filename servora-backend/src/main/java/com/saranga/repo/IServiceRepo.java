package com.saranga.repo;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface IServiceRepo extends JpaRepository<BService, Integer> {

    @Override
    @EntityGraph(attributePaths = "serviceCategory")
    List<BService> findAll();

    @Query(
            value = """
                    select new com.saranga.dto.serviceDto.ServiceResponseDto(
                    s.id, s.name, s.description, s.price, s.duration, s.status, c.id, c.name)
                    from BService s join s.businessList b left join s.serviceCategory c where b.id = :id
                    """,
            countQuery = "select count(s) from BService s join s.businessList b where b.id = :id"
    )
    Page<ServiceResponseDto> findByBusinessList_Id(Integer id, Pageable pageable);

    Optional<BService> findByIdAndStatus(Integer id, Status status);

    List<BService> findAllByStatus(Status status);

    @Query(
            value = "SELECT new com.saranga.dto.serviceDto.ServiceResponseDto( " +
                    " s.id, s.name, s.description, s.price, s.duration, s.status, c.id, c.name)" +
                    " FROM BService s JOIN s.serviceCategory c JOIN s.businessList b WHERE b.id =:id"
    )
    List<ServiceResponseDto> fetchServiceResponseById(Integer id);

    List<Integer> findAllByBusinessList_Id(Integer id);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(
            value = "DELETE FROM bservice_business_list " +
                    " WHERE business_list_id = :businessId " +
                    " AND (:hasIds = false OR bservice_id NOT IN (:newIds))"
            , nativeQuery = true
    )
    void deleteRemovedServices(@Param("businessId") Integer id,@Param("newIds") Collection<Integer> newList,@Param("hasIds") boolean hasIds);

    // 2. Insert new service links (PostgreSQL ignores duplicates automatically)
    @Modifying(clearAutomatically = true)
    @Query(value = """
        INSERT INTO bservice_business_list (bservice_id, business_list_id)
        SELECT s.id, :businessId
        FROM bservice s
        WHERE s.id IN (:newIds)
        AND NOT EXISTS (
            SELECT 1 FROM bservice_business_list bbl 
            WHERE bbl.bservice_id = s.id AND bbl.business_list_id = :businessId
        )
        """, nativeQuery = true)
    void addNewServices(@Param("businessId") Integer businessId,
                        @Param("newIds") Collection<Integer> newIds);
}

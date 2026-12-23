package com.saranga.repo;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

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
}

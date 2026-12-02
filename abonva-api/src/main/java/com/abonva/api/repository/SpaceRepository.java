package com.abonva.api.repository;

import com.abonva.api.domain.Space;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpaceRepository extends JpaRepository<Space, Long> {

	@Query("""
			select distinct s from Space s
			join SpaceMember m on m.space = s
			where m.user.id = :userId
			order by s.id asc
			""")
	List<Space> findAllVisibleTo(@Param("userId") Long userId);

	Optional<Space> findByIdAndOwnerId(Long id, Long ownerId);

	List<Space> findByOwnerId(Long ownerId);
}

package com.abonva.api.repository;

import com.abonva.api.domain.MemberStatus;
import com.abonva.api.domain.SpaceMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpaceMemberRepository extends JpaRepository<SpaceMember, Long> {
	List<SpaceMember> findByUserId(Long userId);

	void deleteByUserId(Long userId);

	void deleteBySpaceId(Long spaceId);

	List<SpaceMember> findBySpaceIdOrderByIdAsc(Long spaceId);

	Optional<SpaceMember> findBySpaceIdAndUserId(Long spaceId, Long userId);

	boolean existsBySpaceIdAndUserId(Long spaceId, Long userId);

	List<SpaceMember> findByUserIdAndStatus(Long userId, MemberStatus status);
}

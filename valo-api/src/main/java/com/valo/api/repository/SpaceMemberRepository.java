package com.valo.api.repository;

import com.valo.api.domain.MemberStatus;
import com.valo.api.domain.SpaceMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpaceMemberRepository extends JpaRepository<SpaceMember, Long> {
	List<SpaceMember> findBySpaceIdOrderByIdAsc(Long spaceId);
	Optional<SpaceMember> findBySpaceIdAndUserId(Long spaceId, Long userId);
	boolean existsBySpaceIdAndUserId(Long spaceId, Long userId);
	List<SpaceMember> findByUserIdAndStatus(Long userId, MemberStatus status);
}

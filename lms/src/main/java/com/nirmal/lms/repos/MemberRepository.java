package com.nirmal.lms.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nirmal.lms.model.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
	Optional<Member> findByMemberId(String memberId);
	
	boolean existsByMemberId(String memberId);

}

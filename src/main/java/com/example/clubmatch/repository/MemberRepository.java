package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // 나중에 로그인할 때, 사용자가 입력한 아이디(username)로 DB에서 회원을 찾기 위한 전용 명령어입니다.
    Optional<Member> findByUsername(String username);
}
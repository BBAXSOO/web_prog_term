package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClubApplicationRepository extends JpaRepository<ClubApplication, Long> {

    // 1. 특정 소모임에 들어온 모든 가입 신청 목록 조회 (방장이 확인할 목록)
    List<ClubApplication> findByClubOrderByIdDesc(Club club);

    // 2. 내가(일반 유저가) 신청한 모든 가입 신청 목록 조회 (마이페이지 확인용)
    List<ClubApplication> findByApplicantOrderByIdDesc(Member applicant);

    // 3. 중복 신청 방지용: 이 유저가 이 소모임에 이미 신청한 내역이 있는지 확인
    Optional<ClubApplication> findByClubAndApplicant(Club club, Member applicant);

    // 4. 방장이 개설한 모임에 들어온 모든 신청서를 긁어오기 위한 메서드

    List<ClubApplication> findByClub(Club club);
}
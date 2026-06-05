package com.example.clubmatch.service;

import com.example.clubmatch.entity.ApplicationStatus;
import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.ClubApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ClubApplicationService {

    private final ClubApplicationRepository clubApplicationRepository;

    public ClubApplicationService(ClubApplicationRepository clubApplicationRepository) {
        this.clubApplicationRepository = clubApplicationRepository;
    }

    /**
     * 1. 소모임 가입 신청 로직
     */
    @Transactional
    public void apply(Club club, Member applicant, String introduction) {
        // 중복 신청 방지 검증
        Optional<ClubApplication> alreadyApplied = clubApplicationRepository.findByClubAndApplicant(club, applicant);
        if (alreadyApplied.isPresent()) {
            throw new IllegalStateException("이미 가입 신청을 완료한 소모임입니다.");
        }

        ClubApplication application = new ClubApplication();
        application.setClub(club);
        application.setApplicant(applicant);
        application.setIntroduction(introduction);
        application.setStatus(ApplicationStatus.PENDING); // 무조건 최초 상태는 대기 중

        clubApplicationRepository.save(application);
    }

    /**
     * 2. 방장의 가입 신청 수락 로직
     */
    @Transactional
    public void approve(Long applicationId, Member host) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 가입 신청입니다."));

        // 권한 검증: 현재 로그인한 사람이 이 소모임의 방장이 맞는지 확인
        if (!application.getClub().getAuthor().getUsername().equals(host.getUsername())) {
            throw new IllegalStateException("가입을 수락할 권한이 없습니다.");
        }

        application.setStatus(ApplicationStatus.APPROVED);
    }

    /**
     * 3. 방장의 가입 신청 거절 로직
     */
    @Transactional
    public void reject(Long applicationId, Member host) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 가입 신청입니다."));

        // 권한 검증
        if (!application.getClub().getAuthor().getUsername().equals(host.getUsername())) {
            throw new IllegalStateException("가입을 거절할 권한이 없습니다.");
        }

        application.setStatus(ApplicationStatus.REJECTED);
    }

    /**
     * 특정 소모임에 들어온 신청 내역 보기 (컨트롤러 바인딩용)
     */
    public List<ClubApplication> getApplicationsByClub(Club club) {
        return clubApplicationRepository.findByClubOrderByIdDesc(club);
    }
}
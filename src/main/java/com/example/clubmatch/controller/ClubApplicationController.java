package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.ApplicationStatus;
import com.example.clubmatch.repository.ClubApplicationRepository;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.service.ClubApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@Controller
public class ClubApplicationController {

    private final ClubApplicationService clubApplicationService;
    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final ClubApplicationRepository clubApplicationRepository;

    public ClubApplicationController(ClubApplicationService clubApplicationService,
                                     ClubRepository clubRepository,
                                     MemberRepository memberRepository,
                                     ClubApplicationRepository clubApplicationRepository) {
        this.clubApplicationService = clubApplicationService;
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.clubApplicationRepository = clubApplicationRepository;
    }

    /**
     * [유저] 소모임 가입 신청 처리
     */
    @PostMapping("/club/{id}/apply")
    public String applyClub(@PathVariable("id") Long id,
                            @RequestParam("introduction") String introduction,
                            Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Club club = clubRepository.findById(id).orElseThrow();
        Member applicant = memberRepository.findByUsername(principal.getName()).orElseThrow();

        try {
            clubApplicationService.apply(club, applicant, introduction);
        } catch (IllegalStateException e) {
            return "redirect:/club/" + id + "?error=" + e.getMessage();
        }

        return "redirect:/club/" + id;
    }

    /**
     * [방장] 가입 신청 수락 처리 (💡 자동 마감 로직 통합 완료)
     */
    @PostMapping("/club/application/{id}/approve")
    public String approveApplication(@PathVariable("id") Long id, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member host = memberRepository.findByUsername(principal.getName()).orElseThrow();

        ClubApplication application = clubApplicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));
        Club club = application.getClub();
        Long clubId = club.getId();

        // 1. 기존의 서비스 수락 로직 호출 (상태가 APPROVED로 변경됨)
        clubApplicationService.approve(id, host);

        // ===================================================================
        // 💡 [황세현 자동 마감 실시간 체크 비즈니스 규칙]
        // 2. 현재 소모임에 가입 승인(APPROVED) 처리된 조원의 총 인원수 카운트
        List<ClubApplication> allApps = clubApplicationRepository.findByClub(club);
        long approvedCount = allApps.stream()
                .filter(app -> app.getStatus() == ApplicationStatus.APPROVED)
                .count();

        // 3. 현재 팀원 수가 최대 모집 인원(memberCount) 이상이면 소모임을 즉시 CLOSED(마감) 상태로 대전환
        if (club.getMemberCount() != null && approvedCount >= Integer.parseInt(club.getMemberCount())) {
            club.setStatus("CLOSED");
            clubRepository.save(club); // 💡 상태 변화 영속성 컨텍스트 반영
        }
        // ===================================================================

        return "redirect:/club/" + clubId;
    }

    /**
     * [방장] 가입 신청 거절 처리
     */
    @PostMapping("/club/application/{id}/reject")
    public String rejectApplication(@PathVariable("id") Long id, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member host = memberRepository.findByUsername(principal.getName()).orElseThrow();

        ClubApplication application = clubApplicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));
        Long clubId = application.getClub().getId();

        clubApplicationService.reject(id, host);

        return "redirect:/club/" + clubId;
    }
}
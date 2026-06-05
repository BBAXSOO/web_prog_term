package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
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
     * [방장] 가입 신청 수락 처리
     */
    @PostMapping("/club/application/{id}/approve")
    public String approveApplication(@PathVariable("id") Long id, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member host = memberRepository.findByUsername(principal.getName()).orElseThrow();

        ClubApplication application = clubApplicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));
        Long clubId = application.getClub().getId();

        clubApplicationService.approve(id, host);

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
package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.ApplicationStatus;
import com.example.clubmatch.repository.ClubApplicationRepository;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final MemberRepository memberRepository;
    private final ClubRepository clubRepository;
    private final ClubApplicationRepository clubApplicationRepository;

    @GetMapping("/member/profile")
    public String profileForm(Principal principal, Model model) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Member member = memberRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));

        // 1. 내가 개설한 소모임 리스트 조회
        List<Club> myClubs = clubRepository.findByAuthor(member);
        if (myClubs == null) myClubs = new ArrayList<>();

        // 2. 내가 보낸 가입 신청 내역 리스트 조회 (신청자 입장)
        List<ClubApplication> myApplications = clubApplicationRepository.findByApplicantOrderByIdDesc(member);
        if (myApplications == null) myApplications = new ArrayList<>();

        // 3. 내가 방장인 모임에 들어온 다른 사람들의 신청 내역 전체 조회 (방장 입장)
        List<ClubApplication> receivedApplications = new ArrayList<>();
        for (Club club : myClubs) {
            List<ClubApplication> clubApps = clubApplicationRepository.findByClub(club);
            if (clubApps != null) {
                receivedApplications.addAll(clubApps);
            }
        }

        // 가입 승인(APPROVED)된 모임이 하나라도 존재하는지 안전 검증
        boolean hasApproved = myApplications.stream()
                .anyMatch(app -> app.getStatus() != null && "APPROVED".equals(app.getStatus().name()));

        model.addAttribute("member", member);
        model.addAttribute("myClubs", myClubs);
        model.addAttribute("myApplications", myApplications);
        model.addAttribute("receivedApplications", receivedApplications);
        model.addAttribute("hasApproved", hasApproved);

        return "profile";
    }

    // 💡 마이페이지 대시보드 내에서 방장이 직접 [수락] 버튼을 눌렀을 때 실행되는 API
    @PostMapping("/member/profile/applications/{id}/approve")
    public String approveApplicationFromProfile(@PathVariable("id") Long applicationId, Principal principal, RedirectAttributes redirectAttributes) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        // 현재 로그인한 유저가 해당 소모임의 방장이 맞는지 보안 권한 검증
        if (!application.getClub().getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "권한이 없습니다.");
        }

        // 엔티티 표준 Setter를 통해 APPROVED 상태값 명확히 주입
        application.setStatus(ApplicationStatus.APPROVED);

        clubApplicationRepository.save(application);
        redirectAttributes.addFlashAttribute("successMessage", "가입 신청을 성공적으로 승인하였습니다! 🎉");
        return "redirect:/member/profile";
    }

    // 💡 마이페이지 대시보드 내에서 방장이 직접 [거절] 버튼을 눌렀을 때 실행되는 API
    @PostMapping("/member/profile/applications/{id}/reject")
    public String rejectApplicationFromProfile(@PathVariable("id") Long applicationId, Principal principal, RedirectAttributes redirectAttributes) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        // 현재 로그인한 유저가 해당 소모임의 방장이 맞는지 보안 권한 검증
        if (!application.getClub().getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "권한이 없습니다.");
        }

        // 엔티티 표준 Setter를 통해 REJECTED 상태값 명확히 주입
        application.setStatus(ApplicationStatus.REJECTED);

        clubApplicationRepository.save(application);
        redirectAttributes.addFlashAttribute("successMessage", "가입 신청을 거절 처리하였습니다.");
        return "redirect:/member/profile";
    }
}
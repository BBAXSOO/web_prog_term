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

        List<Club> myClubs = clubRepository.findByAuthor(member);
        if (myClubs == null) myClubs = new ArrayList<>();

        List<ClubApplication> myApplications = clubApplicationRepository.findByApplicantOrderByIdDesc(member);
        if (myApplications == null) myApplications = new ArrayList<>();

        List<ClubApplication> receivedApplications = new ArrayList<>();
        for (Club club : myClubs) {
            List<ClubApplication> clubApps = clubApplicationRepository.findByClub(club);
            if (clubApps != null) {
                receivedApplications.addAll(clubApps);
            }
        }

        boolean hasApproved = myApplications.stream()
                .anyMatch(app -> app.getStatus() != null && "APPROVED".equals(app.getStatus().name()));

        model.addAttribute("member", member);
        model.addAttribute("myClubs", myClubs);
        model.addAttribute("myApplications", myApplications);
        model.addAttribute("receivedApplications", receivedApplications);
        model.addAttribute("hasApproved", hasApproved);

        return "profile";
    }

    // 💡 마이페이지 프로필 수정 내용 반영 API
    @PostMapping("/member/profile/update")
    public String updateProfile(String department, String studentId, String contact, String skills, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        member.setDepartment(department);
        member.setStudentId(studentId);
        member.setContact(contact);
        member.setSkills(skills); // 💡 핵심 보유 기술 스택 업데이트 저장 처리 완료

        memberRepository.save(member);
        return "redirect:/member/profile";
    }

    @PostMapping("/member/profile/applications/{id}/approve")
    public String approveApplicationFromProfile(@PathVariable("id") Long applicationId, Principal principal, RedirectAttributes redirectAttributes) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));
        Club club = application.getClub();

        if (!club.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "권한이 없습니다.");
        }

        application.setStatus(ApplicationStatus.APPROVED);
        clubApplicationRepository.save(application);

        // 마이페이지 승인 시에도 동일하게 만석 체크 후 자동 마감 처리 연동
        List<ClubApplication> allApps = clubApplicationRepository.findByClub(club);
        long approvedCount = allApps.stream().filter(app -> app.getStatus() == ApplicationStatus.APPROVED).count();
        if (club.getMemberCount() != null && approvedCount >= Integer.parseInt(club.getMemberCount())) {
            club.setStatus("CLOSED");
            clubRepository.save(club);
        }

        redirectAttributes.addFlashAttribute("successMessage", "가입 신청을 성공적으로 승인하였습니다! 🎉");
        return "redirect:/member/profile";
    }

    @PostMapping("/member/profile/applications/{id}/reject")
    public String rejectApplicationFromProfile(@PathVariable("id") Long applicationId, Principal principal, RedirectAttributes redirectAttributes) {
        ClubApplication application = clubApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        if (!application.getClub().getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "권한이 없습니다.");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        clubApplicationRepository.save(application);

        redirectAttributes.addFlashAttribute("successMessage", "가입 신청을 거절 처리하였습니다.");
        return "redirect:/member/profile";
    }
}
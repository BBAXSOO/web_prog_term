package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.ClubApplication;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.ApplicationStatus;
import com.example.clubmatch.entity.Notification; // 💡 알림 엔티티 추가
import com.example.clubmatch.repository.ClubApplicationRepository;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.NotificationRepository; // 💡 알림 저장소 추가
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

    // 💡 1. 알림 저장소 변수 추가
    private final NotificationRepository notificationRepository;

    // 💡 2. 생성자에 알림 저장소 연결
    public ClubApplicationController(ClubApplicationService clubApplicationService,
                                     ClubRepository clubRepository,
                                     MemberRepository memberRepository,
                                     ClubApplicationRepository clubApplicationRepository,
                                     NotificationRepository notificationRepository) {
        this.clubApplicationService = clubApplicationService;
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.clubApplicationRepository = clubApplicationRepository;
        this.notificationRepository = notificationRepository;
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

            // ===================================================================
            // 💡 [알림 발송] 지원자가 가입 신청을 하면 -> '방장'에게 알림 전송!
            Notification noti = new Notification();
            noti.setType("APPLICATION_REQUEST");
            noti.setMessage(applicant.getUsername() + "님이 '" + club.getTitle() + "' 모임에 가입 신청을 보냈습니다. 📝");
            noti.setMember(club.getAuthor()); // 알림 수신자: 모임 개설자(방장)
            notificationRepository.save(noti);
            // ===================================================================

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
        Club club = application.getClub();
        Long clubId = club.getId();

        // 1. 기존의 서비스 수락 로직 호출 (상태가 APPROVED로 변경됨)
        clubApplicationService.approve(id, host);

        // ===================================================================
        // 💡 [알림 발송] 방장이 수락 버튼을 누르면 -> '지원자'에게 축하 알림 전송!
        Notification noti = new Notification();
        noti.setType("APPROVAL_RESULT");
        noti.setMessage("축하합니다! 🎉 '" + club.getTitle() + "' 모임의 가입 신청이 최종 승인되었습니다.");
        noti.setMember(application.getApplicant()); // 알림 수신자: 지원자
        notificationRepository.save(noti);
        // ===================================================================

        // 2. 현재 소모임에 가입 승인(APPROVED) 처리된 조원의 총 인원수 카운트
        List<ClubApplication> allApps = clubApplicationRepository.findByClub(club);
        long approvedCount = allApps.stream()
                .filter(app -> app.getStatus() == ApplicationStatus.APPROVED)
                .count();

        // 3. 현재 팀원 수가 최대 모집 인원 이상이면 소모임을 즉시 CLOSED(마감) 상태로 전환
        if (club.getMemberCount() != null && approvedCount >= Integer.parseInt(club.getMemberCount())) {
            club.setStatus("CLOSED");
            clubRepository.save(club);
        }

        return "redirect:/club/" + clubId;
    }

    /**
     * [방장] 가입 신청 거절 처리
     */
    /**
     * [방장] 가입 신청 거절 처리
     */
    @PostMapping("/club/application/{id}/reject")
    public String rejectApplication(@PathVariable("id") Long id, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member host = memberRepository.findByUsername(principal.getName()).orElseThrow();

        ClubApplication application = clubApplicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        // 💡 오류 해결: 여기서 club 변수를 명시적으로 꺼내줍니다!
        Club club = application.getClub();
        Long clubId = club.getId();

        clubApplicationService.reject(id, host);

        // ===================================================================
        // 💡 [알림 발송] 방장이 거절 버튼을 누르면 -> '지원자'에게 거절 알림 전송!
        Notification noti = new Notification();
        noti.setType("APPROVAL_RESULT");
        noti.setMessage("아쉽게도 '" + club.getTitle() + "' 모임의 가입 심사에서 반려되었습니다. 😢");
        noti.setMember(application.getApplicant()); // 알림 수신자: 지원자
        notificationRepository.save(noti);
        // ===================================================================

        return "redirect:/club/" + clubId;
    }
}
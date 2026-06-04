package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.PersonalSchedule;
import com.example.clubmatch.entity.Schedule;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.PersonalScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class RecommendationController {

    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final PersonalScheduleRepository personalScheduleRepository;

    public RecommendationController(ClubRepository clubRepository, MemberRepository memberRepository, PersonalScheduleRepository personalScheduleRepository) {
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.personalScheduleRepository = personalScheduleRepository;
    }

    @GetMapping("/club/recommend")
    public String recommendClubs(
            @RequestParam(value = "category", required = false) String category,
            Model model, Principal principal) {

        // 1. 로그인 검증
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요한 기능입니다.");
        }

        // 2. 로그인한 회원의 개인 시간표 가져오기
        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        List<PersonalSchedule> mySchedules = personalScheduleRepository.findByMember(member);

        // 3. 모든 소모임을 가져와서 필터링 시작
        List<Club> allClubs = clubRepository.findAll();

        List<Club> recommendedClubs = allClubs.stream()
                // 조건 A: 사용자가 선택한 분야(카테고리) 필터링 (선택 안 했으면 전체 검색)
                .filter(club -> category == null || category.trim().isEmpty() || club.getCategory().contains(category))
                // 조건 B: 개인 시간표와 소모임 시간표가 겹치지 않는 것만 필터링
                .filter(club -> !hasTimeOverlap(club, mySchedules))
                .collect(Collectors.toList());

        model.addAttribute("clubs", recommendedClubs);
        model.addAttribute("selectedCategory", category);
        return "recommend";
    }

    /**
     * 💡 핵심 알고리즘: 소모임의 일정과 개인의 시간표가 겹치는지 체크하는 메서드
     */
    private boolean hasTimeOverlap(Club club, List<PersonalSchedule> mySchedules) {
        for (Schedule clubSched : club.getSchedules()) {
            for (PersonalSchedule mySched : mySchedules) {
                // 1. 같은 요일인지 확인
                if (clubSched.getDayOfWeek().equals(mySched.getDayOfWeek())) {
                    // 2. 시간이 겹치는지 확인 조건: (시작시간A < 종료시간B) && (시작시간B < 종료시간A)
                    if (clubSched.getStartTime().isBefore(mySched.getEndTime()) &&
                            mySched.getStartTime().isBefore(clubSched.getEndTime())) {
                        return true; // 시간이 겹치면 true 반환
                    }
                }
            }
        }
        return false; // 단 하나도 겹치지 않으면 false 반환
    }
}
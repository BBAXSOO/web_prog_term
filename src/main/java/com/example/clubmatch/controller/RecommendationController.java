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
                // 💡 추가: 내가 개설한 소모임은 추천 목록에서 제외 (username 비교)
                .filter(club -> club.getAuthor() == null || !club.getAuthor().getUsername().equals(principal.getName()))

                // 조건 A: 사용자가 선택한 분야(카테고리) 필터링
                .filter(club -> category == null || category.trim().isEmpty() || club.getCategory().contains(category))

                // 조건 B: 개인 시간표와 소모임 시간표가 겹치지 않는 것만 필터링
                .filter(club -> !hasTimeOverlap(club, mySchedules))
                .collect(Collectors.toList());
        model.addAttribute("clubs", recommendedClubs);
        model.addAttribute("selectedCategory", category);
        return "recommend";
    }

    /**
     * 💡 개선된 핵심 알고리즘: 소모임의 [정기 활동 시간] 및 [추가 세부 일정]이 개인 시간표와 겹치는지 모두 체크
     */
    private boolean hasTimeOverlap(Club club, List<PersonalSchedule> mySchedules) {

        // 1. ⚙️ 소모임 생성/수정 시 저장한 '정기 활동 시간' 검사 필터
        if (club.getActivityDay() != null && club.getActivityStartTime() != null && club.getActivityEndTime() != null) {
            for (PersonalSchedule mySched : mySchedules) {
                // 요일이 같고
                if (club.getActivityDay().equals(mySched.getDayOfWeek())) {
                    // 시간이 겹친다면(시간대 중첩 조건 충족 시) 추천 대상에서 즉시 제외
                    if (club.getActivityStartTime().isBefore(mySched.getEndTime()) &&
                            mySched.getStartTime().isBefore(club.getActivityEndTime())) {
                        return true;
                    }
                }
            }
        }

        // 2. ⚙️ 소모임 상세 페이지에서 추가로 등록된 '세부 일정 리스트' 검사 필터
        for (Schedule clubSched : club.getSchedules()) {
            for (PersonalSchedule mySched : mySchedules) {
                // 요일이 같고
                if (clubSched.getDayOfWeek().equals(mySched.getDayOfWeek())) {
                    // 시간이 겹친다면 추천 대상에서 제외
                    if (clubSched.getStartTime().isBefore(mySched.getEndTime()) &&
                            mySched.getStartTime().isBefore(clubSched.getEndTime())) {
                        return true;
                    }
                }
            }
        }

        return false; // 고정 정기 시간 및 추가 일정 모두 겹치지 않는다면 최종 매칭 통과
    }
}
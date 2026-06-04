package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.PersonalSchedule;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.PersonalScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@Controller
public class TimetableController {

    private final PersonalScheduleRepository personalScheduleRepository;
    private final MemberRepository memberRepository;

    public TimetableController(PersonalScheduleRepository personalScheduleRepository, MemberRepository memberRepository) {
        this.personalScheduleRepository = personalScheduleRepository;
        this.memberRepository = memberRepository;
    }

    // 1. 내 시간표 화면 보여주기
    @GetMapping("/member/timetable")
    public String myTimetable(Model model, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        List<PersonalSchedule> schedules = personalScheduleRepository.findByMember(member);

        model.addAttribute("schedules", schedules);
        return "personal-timetable";
    }

    // 2. 새 과목/일정 추가하기
    @PostMapping("/member/timetable/add")
    public String addSchedule(PersonalSchedule schedule, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        schedule.setMember(member);
        personalScheduleRepository.save(schedule);
        return "redirect:/member/timetable";
    }

    // 3. 과목/일정 삭제하기
    @PostMapping("/member/timetable/delete/{id}")
    public String deleteSchedule(@PathVariable Long id) {
        personalScheduleRepository.deleteById(id);
        return "redirect:/member/timetable";
    }
}
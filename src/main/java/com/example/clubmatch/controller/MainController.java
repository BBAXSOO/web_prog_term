package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.repository.ClubRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class MainController {

    private final ClubRepository clubRepository;

    // 이제 MainController는 오직 메인 화면과 소모임 리포지토리만 신경 씁니다.
    public MainController(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    // 1. 기존 메인 화면 출력 (최신 5개만 가져옴)
    @GetMapping("/")
    public String home(Model model) {
        List<Club> clubs = clubRepository.findTop5ByOrderByIdDesc();
        model.addAttribute("clubs", clubs);
        return "index";
    }
}
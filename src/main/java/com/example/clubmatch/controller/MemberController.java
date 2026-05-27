package com.example.clubmatch.controller;

import com.example.clubmatch.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // 1. 회원가입 화면 띄우기
    @GetMapping("/join")
    public String joinForm() {
        return "join";
    }

    // 2. 회원가입 버튼 클릭 시 데이터 처리
    @PostMapping("/join")
    public String join(String username, String password, String nickname, String department, String category) {
        memberService.create(username, password, nickname, department, category);
        return "redirect:/login"; // 가입 완료 후 로그인 페이지로 보냄
    }

    // ==========================================
    // 3. (추가됨) 로그인 화면 띄우기
    // 이 코드가 있어야 /login 주소로 접속했을 때 login.html이 열립니다!
    // ==========================================
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }
}
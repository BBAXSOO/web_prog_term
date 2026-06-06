package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.service.MatchingService;
import com.example.clubmatch.service.MatchingService.MatchingResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class RecommendationController {

    private final MatchingService matchingService;
    private final MemberRepository memberRepository;

    /**
     * 스마트 매칭 실행 및 결과 화면 매핑
     */
    @GetMapping("/club/match")
    public String runSmartMatching(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        // 1. 현재 로그인한 세션 유저 정보 및 프로필 기술 스택 조회
        Member loginMember = memberRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));

        // 2. 방법 A 알고리즘 기반 매칭 결과 상위 3개 호출
        List<MatchingResultDto> matchResults = matchingService.getTopMatches(loginMember);

        // 3. 타임리프 템플릿 렌더링용 데이터 전달
        model.addAttribute("loginMember", loginMember);
        model.addAttribute("matchResults", matchResults);

        return "recommend"; // 💡 세현님의 디렉터리에 있는 'recommend.html' 파일명과 정확히 매칭!
    }
}
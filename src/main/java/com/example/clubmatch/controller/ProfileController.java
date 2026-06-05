package com.example.clubmatch.controller;

//
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.MemberRepository;
import org.springframework.http.HttpStatus;
import com.example.clubmatch.entity.Club;
import com.example.clubmatch.repository.ClubRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
@Controller
public class ProfileController {

    private final MemberRepository memberRepository;
    private final ClubRepository clubRepository;

    // 👇 괄호 안과 중괄호 안에 clubRepository를 각각 추가해 줍니다!
    public ProfileController(MemberRepository memberRepository, ClubRepository clubRepository) {
        this.memberRepository = memberRepository;
        this.clubRepository = clubRepository;
    }

    @GetMapping("/member/profile")
    public String profileForm(Principal principal, Model model) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();

        // 💡 여기서도 findByAuthor 로 바꿔서 호출합니다!
        List<Club> myClubs = clubRepository.findByAuthor(member);

        model.addAttribute("member", member);
        model.addAttribute("myClubs", myClubs);

        return "profile";
    }

    @PostMapping("/member/profile/update")
    public String updateProfile(Principal principal, String contact, String skills,
                                String department, String studentId,
                                RedirectAttributes redirectAttributes) { // 👈 파라미터 추가됨
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");

        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();

        member.setContact(contact);
        member.setSkills(skills);
        member.setDepartment(department);
        member.setStudentId(studentId);

        memberRepository.save(member);

        // 💡 저장 직후 화면에 한 번 띄워줄 알림 메시지 설정
        redirectAttributes.addFlashAttribute("successMessage", "프로필이 성공적으로 저장되었습니다! 🎉");

        return "redirect:/member/profile";
    }
}
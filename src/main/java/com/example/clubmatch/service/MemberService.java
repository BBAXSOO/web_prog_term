package com.example.clubmatch.service;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 로직: 비밀번호를 암호화하여 DB에 저장함
    public void create(String username, String password, String nickname, String department, String category) {
        Member member = new Member();
        member.setUsername(username);
        // 중요: 입력받은 password를 암호화 도구로 감싸서 저장합니다.
        member.setPassword(passwordEncoder.encode(password));
        member.setNickname(nickname);
        member.setDepartment(department);
        member.setCategory(category);

        memberRepository.save(member);
    }
}
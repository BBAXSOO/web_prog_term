package com.example.clubmatch.config;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.service.MemberService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DummyDataLoader {

    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService; // 👈 MemberService 추가

    public DummyDataLoader(ClubRepository clubRepository, MemberRepository memberRepository, MemberService memberService) {
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.memberService = memberService;
    }

    @PostConstruct
    @Transactional
    public void init() {

        // 1. 관리자 계정 생성 (id: admin, pw: admin)
        if (memberRepository.findByUsername("admin").isEmpty()) {
            memberService.create("admin", "admin", "최고관리자", "운영팀", "전체");
            System.out.println("✅ 관리자(admin) 계정 생성 완료");
        }

        // 2. 학생 계정 생성 (id: student, pw: 1234)
        if (memberRepository.findByUsername("student").isEmpty()) {
            memberService.create("student", "1234", "일반학생", "컴퓨터공학과", "IT");
            System.out.println("✅ 학생(student) 계정 생성 완료");
        }

        // 3. 소모임 더미 데이터 40개 생성
        if (clubRepository.count() == 0) {
            // 더미 글의 작성자로 사용할 'student' 계정을 DB에서 불러옵니다.
            Member student = memberRepository.findByUsername("student").orElseThrow();

            for (int i = 1; i <= 40; i++) {
                Club club = new Club();
                // student 객체에서 진짜 '이름'이나 '유저아이디' 글자만 꺼내서 넣어줍니다.
                club.setMember(student.getUsername()); // 또는 student.getNickname() 또는 student.getName()

                club.setTitle("테스트 소모임 제목 " + i); // 💡 아까 엔티티에 추가한 title 필드 적용!
                club.setDepartment("컴퓨터공학과 " + i + "반");
                club.setCategory("스터디");
                club.setMemberCount(String.valueOf((i % 5) + 1));
                club.setDescription("테스트용 소모임 글 " + i);

                clubRepository.save(club);
            }
            System.out.println("✅ 소모임 더미 데이터 40개 생성 완료");
        }
    }
}
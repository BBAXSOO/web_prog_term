package com.example.clubmatch.config;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Comment;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.PersonalSchedule;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.CommentRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.PersonalScheduleRepository;
import com.example.clubmatch.service.MemberService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Component
public class DummyDataLoader {

    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final PersonalScheduleRepository personalScheduleRepository;
    private final CommentRepository commentRepository;

    public DummyDataLoader(ClubRepository clubRepository, MemberRepository memberRepository,
                           MemberService memberService, PersonalScheduleRepository personalScheduleRepository,
                           CommentRepository commentRepository) {
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.memberService = memberService;
        this.personalScheduleRepository = personalScheduleRepository;
        this.commentRepository = commentRepository;
    }

    @PostConstruct
    @Transactional
    public void init() {

        // 1. 최고 관리자 계정 생성
        if (memberRepository.findByUsername("admin").isEmpty()) {
            memberService.create("admin", "admin", "최고관리자", "운영팀", "전체");
            System.out.println("✅ 관리자(admin) 계정 생성 완료");
        }

        // 2. 테스트 학생 1 생성 (id: student, pw: 1234)
        // 💡 해결: void 반환형에 맞게 분리한 후 repository로 객체를 다시 찾아와 기술 스택 주입
        if (memberRepository.findByUsername("student").isEmpty()) {
            memberService.create("student", "1234", "일반학생A", "컴퓨터공학과", "웹 개발");

            Member member = memberRepository.findByUsername("student").orElseThrow();
            member.setSkills("Java, Spring Boot, MySQL, HTML");
            memberRepository.save(member);
            System.out.println("✅ 학생(student) 계정 생성 및 기술 스택 초기화 완료");
        }

        // 3. 테스트 학생 2 생성 (id: student2, pw: 1234)
        if (memberRepository.findByUsername("student2").isEmpty()) {
            memberService.create("student2", "1234", "일반학생B", "시각디자인학과", "인공지능");

            Member member = memberRepository.findByUsername("student2").orElseThrow();
            member.setSkills("Python, PyTorch, Linear Algebra");
            memberRepository.save(member);
            System.out.println("✅ 학생(student2) 계정 생성 및 기술 스택 초기화 완료");
        }

        // 3-1. 테스트 학생 3 생성
        if (memberRepository.findByUsername("student3").isEmpty()) {
            memberService.create("student3", "1234", "일반학생C", "경영학과", "마케팅");

            Member member = memberRepository.findByUsername("student3").orElseThrow();
            member.setSkills("Excel, PPT, GA4");
            memberRepository.save(member);
            System.out.println("✅ 학생(student3) 계정 생성 및 기술 스택 초기화 완료");
        }

        // 4. 학생 1(student)의 개인 시간표 더미 데이터 생성
        Member student = memberRepository.findByUsername("student").orElseThrow();
        if (personalScheduleRepository.findByMember(student).isEmpty()) {
            PersonalSchedule ps1 = new PersonalSchedule();
            ps1.setMember(student);
            ps1.setDayOfWeek("월");
            ps1.setStartTime(LocalTime.of(10, 0));
            ps1.setEndTime(LocalTime.of(12, 0));
            ps1.setSubjectName("데이터베이스 실습");
            personalScheduleRepository.save(ps1);

            PersonalSchedule ps2 = new PersonalSchedule();
            ps2.setMember(student);
            ps2.setDayOfWeek("수");
            ps2.setStartTime(LocalTime.of(14, 0));
            ps2.setEndTime(LocalTime.of(17, 0));
            ps2.setSubjectName("운영체제 론");
            personalScheduleRepository.save(ps2);

            System.out.println("✅ 학생1(student)의 개인 시간표 생성 완료");
        }

        // 5. 복합 소모임 더미 데이터 40개 생성
        if (clubRepository.count() == 0) {
            Member student3 = memberRepository.findByUsername("student3").orElseThrow();

            String[] categories = {"웹 개발", "인공지능", "마케팅", "자격증", "친목"};
            String[] days = {"월", "화", "수", "목", "금"};

            for (int i = 1; i <= 40; i++) {
                Club club = new Club();

                if (i % 2 == 0) {
                    club.setAuthor(student);
                } else {
                    club.setAuthor(student3);
                }

                club.setTitle("Campus 매칭 소모임 " + i);
                club.setDepartment((i % 2 == 0 ? "컴퓨터공학과 " : "경영학과 ") + (i % 4 + 1) + "반");

                String category = categories[i % categories.length];
                club.setCategory(category);
                club.setMemberCount(String.valueOf((i % 5) + 2));
                club.setDescription("안녕하세요! 함께 활동할 크루를 모집합니다. 열정적인 학생분들의 많은 참여 바랍니다. 글 일련번호: " + i);
                club.setStatus("RECRUITING");

                if ("웹 개발".equals(category)) {
                    club.setRequiredTech("Java, Spring Boot, MySQL");
                } else if ("인공지능".equals(category)) {
                    club.setRequiredTech("Python, PyTorch, NumPy");
                } else if ("마케팅".equals(category)) {
                    club.setRequiredTech("Excel, PPT, Photoshop");
                } else {
                    club.setRequiredTech("None");
                }

                String targetDay = days[i % days.length];
                club.setActivityDay(targetDay);

                if (i % 4 == 0) {
                    club.setActivityDay("월");
                    club.setActivityStartTime(LocalTime.of(11, 0));
                    club.setActivityEndTime(LocalTime.of(13, 0));
                } else if (i % 4 == 1) {
                    club.setActivityDay("수");
                    club.setActivityStartTime(LocalTime.of(15, 0));
                    club.setActivityEndTime(LocalTime.of(16, 30));
                } else {
                    club.setActivityStartTime(LocalTime.of(18, 0));
                    club.setActivityEndTime(LocalTime.of(20, 0));
                }

                clubRepository.save(club);

                if (i <= 10) {
                    Comment dummyComment = new Comment();
                    dummyComment.setClub(club);
                    dummyComment.setAuthor(i % 2 == 0 ? student3 : student);
                    dummyComment.setContent("우와, 여기 소모임 조건 정말 좋네요! 참여하고 싶습니다.");
                    commentRepository.save(dummyComment);
                }
            }
            System.out.println("✅ 필수 요구 기술(requiredTech) 인프라가 적용된 소모임 데이터 40개 생성 완료");
        }
    }
}
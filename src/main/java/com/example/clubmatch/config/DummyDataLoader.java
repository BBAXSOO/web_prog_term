package com.example.clubmatch.config;

import com.example.clubmatch.entity.*;
import com.example.clubmatch.repository.*;
import com.example.clubmatch.service.MemberService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Component
public class DummyDataLoader {

    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final PersonalScheduleRepository personalScheduleRepository; // 💡 추가
    private final CommentRepository commentRepository;                   // 💡 추가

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
        if (memberRepository.findByUsername("student").isEmpty()) {
            memberService.create("student", "1234", "일반학생A", "컴퓨터공학과", "IT");
            System.out.println("✅ 학생(student) 계정 생성 완료");
        }

        // 3. 테스트 학생 2 생성 (id: student2, pw: 1234) -> 💡 권한 분리 테스트용 (남이 쓴 글 보기 용도)
        if (memberRepository.findByUsername("student2").isEmpty()) {
            memberService.create("student2", "1234", "일반학생B", "시각디자인학과", "예술");
            System.out.println("✅ 학생(student2) 계정 생성 완료");
        }

        // 4. 학생 1(student)의 개인 시간표 더미 데이터 생성 -> 💡 추천 매칭 검증용
        Member student = memberRepository.findByUsername("student").orElseThrow();
        if (personalScheduleRepository.findByMember(student).isEmpty()) {
            // 월요일 10:00 ~ 12:00 전공 수업
            PersonalSchedule ps1 = new PersonalSchedule();
            ps1.setMember(student);
            ps1.setDayOfWeek("월");
            ps1.setStartTime(LocalTime.of(10, 0));
            ps1.setEndTime(LocalTime.of(12, 0));
            ps1.setSubjectName("데이터베이스 실습");
            personalScheduleRepository.save(ps1);

            // 수요일 14:00 ~ 17:00 전공 수업
            PersonalSchedule ps2 = new PersonalSchedule();
            ps2.setMember(student);
            ps2.setDayOfWeek("수");
            ps2.setStartTime(LocalTime.of(14, 0));
            ps2.setEndTime(LocalTime.of(17, 0));
            ps2.setSubjectName("운영체제 론");
            personalScheduleRepository.save(ps2);

            System.out.println("✅ 학생1(student)의 개인 시간표 생성 완료 (월 10-12, 수 14-17 수업 있음)");
        }

        // 5. 복합 소모임 더미 데이터 40개 생성
        if (clubRepository.count() == 0) {
            Member student2 = memberRepository.findByUsername("student2").orElseThrow();

            // 다채로운 테스트를 위한 카테고리 및 요일 배열 정의
            String[] categories = {"스터디", "문화예술", "스포츠", "자격증", "친목"};
            String[] days = {"월", "화", "수", "목", "금"};

            for (int i = 1; i <= 40; i++) {
                Club club = new Club();

                // 번갈아가면서 작성자 지정 (짝수는 student, 홀수는 student2가 방장)
                if (i % 2 == 0) {
                    club.setAuthor(student);
                } else {
                    club.setAuthor(student2);
                }

                club.setTitle("Campus 매칭 소모임 " + i);
                club.setDepartment((i % 2 == 0 ? "컴퓨터공학과 " : "시각디자인학과 ") + (i % 4 + 1) + "반");

                // 카테고리 다변화
                String category = categories[i % categories.length];
                club.setCategory(category);
                club.setMemberCount(String.valueOf((i % 5) + 2)); // 2명 ~ 6명 모집
                club.setDescription("안녕하세요! 함께 활동할 크루를 모집합니다. 편하게 지원해주세요. 글 일련번호: " + i);

                // 💡 활동 시간 다양하게 분산화 (일부는 student의 전공 수업 시간과 겹치게 배치)
                String targetDay = days[i % days.length];
                club.setActivityDay(targetDay);

                if (i % 4 == 0) {
                    // student의 월요일 수업(10~12)과 무조건 겹치는 소모임 시간대 생성
                    club.setActivityDay("월");
                    club.setActivityStartTime(LocalTime.of(11, 0));
                    club.setActivityEndTime(LocalTime.of(13, 0));
                } else if (i % 4 == 1) {
                    // student의 수요일 수업(14~17)과 무조건 겹치는 소모임 시간대 생성
                    club.setActivityDay("수");
                    club.setActivityStartTime(LocalTime.of(15, 0));
                    club.setActivityEndTime(LocalTime.of(16, 30));
                } else {
                    // 전혀 겹치지 않는 안전한 시간대 생성 (저녁 시간 등)
                    club.setActivityStartTime(LocalTime.of(18, 0));
                    club.setActivityEndTime(LocalTime.of(20, 0));
                }

                clubRepository.save(club);

                // 💡 UI 레이아웃 테스트용 초기 댓글 1개씩 추가 상주
                if (i <= 10) {
                    Comment dummyComment = new Comment();
                    dummyComment.setClub(club);
                    dummyComment.setAuthor(i % 2 == 0 ? student2 : student); // 상대방 글에 댓글 달기
                    dummyComment.setContent("우와, 여기 소모임 조건 정말 좋네요! 참여하고 싶습니다.");
                    commentRepository.save(dummyComment);
                }
            }
            System.out.println("✅ 다변화된 소모임 및 댓글 샘플 더미 데이터 40개 생성 완료");
        }
    }
}
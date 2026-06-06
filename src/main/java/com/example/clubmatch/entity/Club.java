package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ArrayList;

@Entity
@Getter @Setter
public class Club {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Member author;      // 작성자 회원 정보

    private String title;
    private String department;  // 학과
    private String category;    // 모집 분야
    private String memberCount; // 모집 인원

    // 💡 [요구사항 명세서 2.2 반영] 소모임이 요구하는 필수 기술 스택 필드 원천 설계 추가
    private String requiredTech; // 예: "Java, Spring, MySQL"

    @Column(columnDefinition = "TEXT")
    private String description; // 소개 글

    // 소모임 모집 상태 필드 (기본값: RECRUITING)
    private String status = "RECRUITING"; // RECRUITING(모집중), CLOSED(모집완료)

    // 기존 activityTime 구조화 분리 데이터
    private String activityDay;         // 활동 요일 (월, 화, 수...)
    private LocalTime activityStartTime; // 활동 시작 시간
    private LocalTime activityEndTime;   // 활동 종료 시간

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();
}
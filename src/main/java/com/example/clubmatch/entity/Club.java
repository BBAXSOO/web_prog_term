package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalTime; // 💡 LocalTime 지정을 위해 추가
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

    @Column(columnDefinition = "TEXT")
    private String description; // 소개 글

    // 💡 변경: 기존 activityTime 문자열을 구조화된 시간 데이터로 분리
    private String activityDay;         // 활동 요일 (월, 화, 수...)
    private LocalTime activityStartTime; // 활동 시작 시간
    private LocalTime activityEndTime;   // 활동 종료 시간

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();
}//
package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Entity // 이 클래스가 DB의 테이블과 1:1로 매칭됨을 의미
@Getter @Setter
public class Club {
    @Id // 기본키(PK) 설정
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 번호 자동 증가
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")

    private Member member;

    private String name;        // 작성자 이름
    private String department;  // 학과
    private String category;    // 모집 분야 (예: 자격증 공부)
    private String memberCount; // 모집 인원

    @Column(columnDefinition = "TEXT")
    private String description; // 소개 글

    private LocalDateTime createdAt = LocalDateTime.now(); // 등록일시

    //mappedBy는 Comment 클래스에 있는 변수 이름인 'club'과 연결된다는 뜻
    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();
}
package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 👇 이 줄을 새로 추가해 주세요!
    private String title; // 소모임 게시글 제목

    private String name;        // 작성자 이름 (또는 동아리 이름)
    private String department;  // 학과
    private String category;    // 모집 분야
    private Integer memberCount;// 모집 인원

    @Column(columnDefinition = "TEXT")
    private String description; // 소개 글

    // ... 기존에 있던 나머지 코드들 (Member나 Schedule 연동 등)
}
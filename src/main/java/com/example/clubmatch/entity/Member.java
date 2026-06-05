package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true) // 아이디는 중복될 수 없음
    private String username; // 로그인 ID

    private String password; // 암호화된 비밀번호

    private String nickname; // 실제 이름 또는 닉네임

    private String department; // 전공 (매칭 2순위 데이터)

    private String category;   // 관심 분야 (매칭 1순위 데이터)

    //마이페이지 관련 정의
    private String contact; // 연락처
    @Column(columnDefinition = "TEXT")
    private String skills; // 개인의 보유 기술 및 스택

    private String profile_depart; // 마이페이지 학과
    private String studentId;  // 학번



    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER; // 권한 (기본값: 일반유저)
}
package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;     // 알림 종류 (예: "APPROVAL_RESULT", "APPLICATION_REQUEST")
    private String message;  // 화면에 띄울 알림 본문 텍스트
    private boolean isRead = false; // 읽음 여부 확인용
    private LocalDateTime createdAt = LocalDateTime.now();

    // 이 알림을 수신할 회원 정보 연동
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;
}
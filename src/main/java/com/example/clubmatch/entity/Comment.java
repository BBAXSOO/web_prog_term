package com.example.clubmatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content; // 댓글 내용
    private String author;  // 작성자 이름
    private LocalDateTime createdAt = LocalDateTime.now();

    // 핵심: 여러 개의 댓글(Many)이 하나의 소모임(One)에 연결됨
    @ManyToOne
    @JoinColumn(name = "club_id") // DB에 club_id라는 이름의 외래키 기둥이 세워짐
    private Club club;
}
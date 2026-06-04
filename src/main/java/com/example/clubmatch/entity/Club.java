package com.example.clubmatch.entity;

import ch.qos.logback.core.net.SMTPAppenderBase;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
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

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "club", cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();

}
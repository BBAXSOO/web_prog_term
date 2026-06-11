package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 알림의 주인(Member)을 찾아서 최신순(내림차순)으로 정렬해 가져오는 주문서
    List<Notification> findByMemberOrderByCreatedAtDesc(Member member);

}
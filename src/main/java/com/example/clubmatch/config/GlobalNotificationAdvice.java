package com.example.clubmatch.config;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.Notification;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.NotificationRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class GlobalNotificationAdvice {

    private final MemberRepository memberRepository;
    private final NotificationRepository notificationRepository;

    public GlobalNotificationAdvice(MemberRepository memberRepository, NotificationRepository notificationRepository) {
        this.memberRepository = memberRepository;
        this.notificationRepository = notificationRepository;
    }

    @ModelAttribute
    public void addNotificationsToModel(Model model, Principal principal) {
        if (principal != null) {
            memberRepository.findByUsername(principal.getName()).ifPresent(member -> {
                List<Notification> notifications = notificationRepository.findByMemberOrderByCreatedAtDesc(member);
                model.addAttribute("globalNotifications", notifications);

                // 읽지 않은 안읽은 알림 갯수 세기
                long unreadCount = notifications.stream().filter(n -> !n.isRead()).count();
                model.addAttribute("unreadNotificationCount", unreadCount);
            });
        } else {
            model.addAttribute("globalNotifications", new ArrayList<Notification>());
            model.addAttribute("unreadNotificationCount", 0);
        }
    }
}
package com.example.clubmatch.controller;

import com.example.clubmatch.entity.*;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.CommentRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.ScheduleRepository;
import com.example.clubmatch.repository.ClubApplicationRepository;
import com.example.clubmatch.service.ClubApplicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;

import java.security.Principal;
import java.util.List;

@Controller
public class ClubController {

    private final ClubRepository clubRepository;
    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;
    private final ScheduleRepository scheduleRepository;
    private final ClubApplicationService clubApplicationService;
    private final ClubApplicationRepository clubApplicationRepository;

    public ClubController(ClubRepository clubRepository, CommentRepository commentRepository,
                          MemberRepository memberRepository, ScheduleRepository scheduleRepository,
                          ClubApplicationService clubApplicationService,
                          ClubApplicationRepository clubApplicationRepository) {
        this.clubRepository = clubRepository;
        this.commentRepository = commentRepository;
        this.memberRepository = memberRepository;
        this.scheduleRepository = scheduleRepository;
        this.clubApplicationService = clubApplicationService;
        this.clubApplicationRepository = clubApplicationRepository;
    }

    // 1. 소모임 목록 조회 (페이징 및 통합 검색 기능 포함)
    @GetMapping("/club/list")
    public String clubList(Model model,
                           @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                           String searchKeyword) {
        Page<Club> clubs;
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            clubs = clubRepository.findAll(pageable);
        } else {
            // 💡 [기능 수정] 확장된 레포지토리 메서드에 검색어를 인자별로 매핑하여 다각도 검색을 수행합니다.
            clubs = clubRepository.findByTitleContainingOrCategoryContainingOrDepartmentContainingOrAuthorNicknameContainingOrAuthorUsernameContaining(
                    searchKeyword, searchKeyword, searchKeyword, searchKeyword, searchKeyword, pageable
            );
        }
        model.addAttribute("clubs", clubs);
        model.addAttribute("searchKeyword", searchKeyword);
        return "club-list";
    }

    // 2. 소모임 개설 폼 이동
    @GetMapping("/club/new")
    public String createClubForm(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        return "create-club";
    }

    // 3. 소모임 개설 처리 (POST)
    @PostMapping("/club/new")
    public String saveClub(Club club, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        club.setAuthor(member);
        club.setStatus("RECRUITING");
        clubRepository.save(club);
        return "redirect:/";
    }

    // 4. 소모임 상세보기 화면
    @GetMapping("/club/{id}")
    public String clubDetail(@PathVariable Long id, Model model, Principal principal) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));

        model.addAttribute("club", club);

        if (principal != null) {
            Member loginMember = memberRepository.findByUsername(principal.getName()).orElseThrow();
            model.addAttribute("loginMember", loginMember);

            List<ClubApplication> clubApps = clubApplicationService.getApplicationsByClub(club);

            if (club.getAuthor() != null && club.getAuthor().getUsername().equals(principal.getName())) {
                model.addAttribute("applications", clubApps);
            } else {
                ClubApplication myApplication = clubApps.stream()
                        .filter(app -> app.getApplicant().getUsername().equals(loginMember.getUsername()))
                        .findFirst()
                        .orElse(null);

                model.addAttribute("myApplication", myApplication);
            }
        }

        return "club-detail";
    }

    // 5. 소모임 수정 폼 이동
    @GetMapping("/club/edit/{id}")
    public String editClubForm(@PathVariable Long id, Model model, Principal principal) {
        Club club = clubRepository.findById(id).orElseThrow();
        if (!club.getAuthor().getUsername().equals(principal.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);

        model.addAttribute("club", club);
        return "edit-club";
    }

    // 6. 소모임 수정 처리
    @PostMapping("/club/edit/{id}")
    public String updateClub(@PathVariable Long id, Club club, Principal principal) {
        Club originalClub = clubRepository.findById(id).orElseThrow();
        if (!originalClub.getAuthor().getUsername().equals(principal.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);

        originalClub.setTitle(club.getTitle());
        originalClub.setDepartment(club.getDepartment());
        originalClub.setCategory(club.getCategory());
        originalClub.setMemberCount(club.getMemberCount());
        originalClub.setRequiredTech(club.getRequiredTech());
        originalClub.setDescription(club.getDescription());

        originalClub.setActivityDay(club.getActivityDay());
        originalClub.setActivityStartTime(club.getActivityStartTime());
        originalClub.setActivityEndTime(club.getActivityEndTime());

        clubRepository.save(originalClub);
        return "redirect:/club/" + id;
    }

    // 7. 소모임 삭제 처리
    @PostMapping("/club/delete/{id}")
    public String deleteClub(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        boolean isAuthor = club.getAuthor() != null &&
                club.getAuthor().getUsername().equals(authentication.getName());

        if (!isAdmin && !isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        clubRepository.deleteById(id);
        return "redirect:/";
    }

    // 8. 댓글 작성 처리
    @PostMapping("/club/{clubId}/comment")
    public String addComment(@PathVariable Long clubId, Comment comment, Authentication authentication) {
        Member member = memberRepository.findByUsername(authentication.getName()).orElseThrow();

        comment.setAuthor(member);
        comment.setClub(clubRepository.findById(clubId).orElseThrow());

        commentRepository.save(comment);
        return "redirect:/club/" + clubId;
    }

    // 9. 댓글 수정 처리
    @PostMapping("/club/{clubId}/comment/{commentId}/edit")
    public String editComment(@PathVariable Long clubId, @PathVariable Long commentId,
                              String content, Authentication authentication) {
        Comment comment = commentRepository.findById(commentId).orElseThrow();

        boolean isAuthor = comment.getAuthor() != null &&
                comment.getAuthor().getUsername().equals(authentication.getName());

        if (!isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "댓글 수정 권한이 없습니다.");
        }

        comment.setContent(content);
        commentRepository.save(comment);
        return "redirect:/club/" + clubId;
    }

    // 10. 댓글 삭제 처리
    @PostMapping("/club/{clubId}/comment/{commentId}/delete")
    public String deleteComment(@PathVariable Long clubId, @PathVariable Long commentId, Authentication authentication) {
        Comment comment = commentRepository.findById(commentId).orElseThrow();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        boolean isAuthor = comment.getAuthor() != null &&
                comment.getAuthor().getUsername().equals(authentication.getName());

        if (!isAdmin && !isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "댓글 삭제 권한이 없습니다.");
        }

        commentRepository.deleteById(commentId);
        return "redirect:/club/" + clubId;
    }

    // 11. 소모임 일정(시간표) 추가 처리
    @PostMapping("/club/{clubId}/schedule")
    public String addSchedule(@PathVariable Long clubId, Schedule schedule, Principal principal) {
        Club club = clubRepository.findById(clubId).orElseThrow();

        if (!club.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "일정 등록 권한이 없습니다.");
        }

        schedule.setClub(club);
        scheduleRepository.save(schedule);
        return "redirect:/club/" + clubId;
    }

    // 12. 소모임 일정(시간표) 삭제 처리
    @PostMapping("/club/{clubId}/schedule/{scheduleId}/delete")
    public String deleteSchedule(@PathVariable Long clubId, @PathVariable Long scheduleId, Principal principal) {
        Schedule schedule = scheduleRepository.findById(scheduleId).orElseThrow();
        Club club = clubRepository.findById(clubId).orElseThrow();

        if (!club.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "일정 삭제 권한이 없습니다.");
        }

        scheduleRepository.deleteById(scheduleId);
        return "redirect:/club/" + clubId;
    }
}
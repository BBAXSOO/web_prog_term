package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Comment;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.Schedule;
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.CommentRepository;
import com.example.clubmatch.repository.MemberRepository;
import com.example.clubmatch.repository.ScheduleRepository;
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
@Controller
public class ClubController {

    private final ClubRepository clubRepository;
    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;
    private final ScheduleRepository scheduleRepository;

    public ClubController(ClubRepository clubRepository, CommentRepository commentRepository, MemberRepository memberRepository, ScheduleRepository scheduleRepository) {
        this.clubRepository = clubRepository;
        this.commentRepository = commentRepository;
        this.memberRepository = memberRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @GetMapping("/club/list")
    public String clubList(Model model, @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable, String searchKeyword) {
        Page<Club> clubs;
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            clubs = clubRepository.findAll(pageable);
        } else {
            clubs = clubRepository.findByAuthorUsernameContainingOrCategoryContaining(searchKeyword, searchKeyword, pageable);
        }
        model.addAttribute("clubs", clubs);
        model.addAttribute("searchKeyword", searchKeyword);
        return "club-list";
    }

    @GetMapping("/club/new")
    public String createClubForm() { return "create-club"; }

    @PostMapping("/club/new")
    public String saveClub(Club club, Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Member member = memberRepository.findByUsername(principal.getName()).orElseThrow();
        club.setAuthor(member);
        clubRepository.save(club);
        return "redirect:/";
    }

    // 4. 상세보기 화면: 권한 검증 없이 누구나 접근 가능
    @GetMapping("/club/{id}")
    public String clubDetail(@PathVariable Long id, Model model) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));

        // 상세 페이지에는 작성자 본인 확인이 필요 없습니다.
        model.addAttribute("club", club);
        return "club-detail";
    }

    @GetMapping("/club/edit/{id}")
    public String editClubForm(@PathVariable Long id, Model model, Principal principal) {
        Club club = clubRepository.findById(id).orElseThrow();
        if (!club.getAuthor().getUsername().equals(principal.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        model.addAttribute("club", club);
        return "edit-club";
    }

    @PostMapping("/club/edit/{id}")
    public String updateClub(@PathVariable Long id, Club club, Principal principal) {
        Club originalClub = clubRepository.findById(id).orElseThrow();
        if (!originalClub.getAuthor().getUsername().equals(principal.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        club.setId(id);
        club.setAuthor(originalClub.getAuthor());
        clubRepository.save(club);
        return "redirect:/club/" + id;
    }

    // 댓글 작성: 화면에서 넘겨받는 이름(author)은 무시하고 서버가 직접 세팅
    @PostMapping("/club/{clubId}/comment")
    public String addComment(@PathVariable Long clubId, Comment comment, Authentication authentication) {
        // 1. 현재 로그인한 사용자 정보 꺼내기
        Member member = memberRepository.findByUsername(authentication.getName()).orElseThrow();

        // 2. 댓글 작성자를 현재 로그인한 사람으로 고정
        comment.setAuthor(member);
        comment.setClub(clubRepository.findById(clubId).orElseThrow());

        commentRepository.save(comment);
        return "redirect:/club/" + clubId;
    }

    @PostMapping("/club/{clubId}/comment/{commentId}/delete")
    public String deleteComment(@PathVariable Long clubId, @PathVariable Long commentId, Authentication authentication) {
        Comment comment = commentRepository.findById(commentId).orElseThrow();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        // ⚠️ 주의: comment.getAuthor().getUsername() 으로 진짜 아이디를 비교합니다.
        boolean isAuthor = comment.getAuthor() != null &&
                comment.getAuthor().getUsername().equals(authentication.getName());

        if (!isAdmin && !isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "댓글 삭제 권한이 없습니다.");
        }

        commentRepository.deleteById(commentId);
        return "redirect:/club/" + clubId;
    }

    @PostMapping("/club/delete/{id}")
    public String deleteClub(@PathVariable Long id, Authentication authentication) {
        // 1. 로그인 여부 먼저 확인
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        // 2. 현재 로그인한 사용자가 관리자(ADMIN) 권한인지 확인
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        // 3. 현재 로그인한 사용자가 글 작성자인지 확인
        boolean isAuthor = club.getAuthor() != null &&
                club.getAuthor().getUsername().equals(authentication.getName());

        // 4. 핵심 로직: 관리자도 아니고 작성자도 아니면 가차 없이 403 에러 발생!
        if (!isAdmin && !isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        // 권한이 확인된 사람만 삭제 진행
        clubRepository.deleteById(id);
        return "redirect:/";
    }

    // 💡 댓글 수정: 작성자 본인만 내용 변경 가능
    @PostMapping("/club/{clubId}/comment/{commentId}/edit")
    public String editComment(@PathVariable Long clubId, @PathVariable Long commentId,
                              String content, Authentication authentication) {

        Comment comment = commentRepository.findById(commentId).orElseThrow();

        // ⚠️ 작성자 본인인지 확인 (어드민이더라도 남의 댓글 내용을 마음대로 바꾸는 것은 보통 막습니다)
        boolean isAuthor = comment.getAuthor() != null &&
                comment.getAuthor().getUsername().equals(authentication.getName());

        if (!isAuthor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "댓글 수정 권한이 없습니다.");
        }

        // 내용 업데이트 후 저장
        comment.setContent(content);
        commentRepository.save(comment);

        return "redirect:/club/" + clubId;
    }


    // 11. 시간표 삭제하기 (POST)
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


}
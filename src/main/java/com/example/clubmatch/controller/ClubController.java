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
import com.example.clubmatch.repository.ScheduleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // 👈 올바른 패키지로 자동 수정되었습니다.
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Controller
public class ClubController {

    private final ClubRepository clubRepository;
    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;
    private final ScheduleRepository scheduleRepository;
    // 생성자를 통해 소모임, 댓글, 회원 저장소를 모두 주입받습니다.
    public ClubController(ClubRepository clubRepository, CommentRepository commentRepository, MemberRepository memberRepository, ScheduleRepository scheduleRepository) {
        this.clubRepository = clubRepository;
        this.commentRepository = commentRepository;
        this.memberRepository = memberRepository;
        this.scheduleRepository = scheduleRepository;
    }

    // 1. 전체 소모임 목록 화면 보여주기 (페이징 & 검색)
    @GetMapping("/club/list")
    public String clubList(Model model, @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable, String searchKeyword) {
        Page<Club> clubs;
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            clubs = clubRepository.findAll(pageable);
        } else {
            clubs = clubRepository.findAll(pageable); // 엔티티 변경에 따른 임시 보완 코드 유지
        }
        model.addAttribute("clubs", clubs);
        model.addAttribute("searchKeyword", searchKeyword);
        return "club-list";
    }

    // 2. 글쓰기 화면 보여주기 (GET)
    @GetMapping("/club/new")
    public String createClubForm() {
        return "create-club";
    }

    // 3. 작성된 데이터 DB에 저장하기 + 작성자 연동 (POST)
    @PostMapping("/club/new")
    public String saveClub(Club club, Principal principal) {
        Member member = memberRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "로그인이 필요합니다."));

        club.setMember(member); // 시큐리티에서 꺼낸 로그인 회원 정보 매핑
        clubRepository.save(club);
        return "redirect:/";
    }

    // 4. 상세보기 화면 보여주기 (GET)
    @GetMapping("/club/{id}")
    public String clubDetail(@PathVariable Long id, Model model) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));
        model.addAttribute("club", club);
        return "club-detail";
    }

    // 5. 수정 화면 보여주기 + 본인 검증 방패 (GET)
    @GetMapping("/club/edit/{id}")
    public String editClubForm(@PathVariable Long id, Model model, Principal principal) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));

        // 보안 방패: 글쓴이와 로그인한 사람이 다르면 차단
        if (!club.getMember().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }

        model.addAttribute("club", club);
        return "edit-club";
    }

    // 6. 변경된 데이터 저장하기 + 본인 검증 방패 (POST)
    @PostMapping("/club/edit/{id}")
    public String updateClub(@PathVariable Long id, Club club, Principal principal) {
        Club originalClub = clubRepository.findById(id).orElseThrow();

        if (!originalClub.getMember().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }

        club.setId(id);
        club.setMember(originalClub.getMember()); // 원래 글쓴이 정보 유지
        clubRepository.save(club);
        return "redirect:/club/" + id;
    }

    // 7. 데이터 삭제하기 + 본인 검증 방패 (POST)
    @PostMapping("/club/delete/{id}")
    public String deleteClub(@PathVariable Long id, Principal principal) {
        Club club = clubRepository.findById(id).orElseThrow();

        if (!club.getMember().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "삭제 권한이 없습니다.");
        }

        clubRepository.deleteById(id);
        return "redirect:/";
    }

    // 8. 댓글 저장하기 (POST)
    @PostMapping("/club/{clubId}/comment")
    public String addComment(@PathVariable Long clubId, Comment comment) {
        Club club = clubRepository.findById(clubId).orElseThrow();
        comment.setClub(club);
        commentRepository.save(comment);
        return "redirect:/club/" + clubId;
    }

    // 9. 댓글 삭제하기 (POST)
    @PostMapping("/club/{clubId}/comment/{commentId}/delete")
    public String deleteComment(@PathVariable Long clubId, @PathVariable Long commentId) {
        commentRepository.deleteById(commentId);
        return "redirect:/club/" + clubId;
    }

    // ----------- 추가 부분 ------------------
    // 10. 시간표(일정) 저장하기 (POST)
    @PostMapping("/club/{clubId}/schedule")
    public String addSchedule(@PathVariable Long clubId, Schedule schedule, Principal principal) {
        Club club = clubRepository.findById(clubId).orElseThrow();

        // 방패: 소모임 개설자만 시간표를 추가할 수 있게 하려면 주석을 푸세요
        /*
        if (!club.getMember().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "일정 등록 권한이 없습니다.");
        }
        */

        schedule.setClub(club);
        scheduleRepository.save(schedule);
        return "redirect:/club/" + clubId; // 저장 후 다시 상세 보기 화면으로 이동
    }

    // 11. 시간표 삭제하기 (POST)
    @PostMapping("/club/{clubId}/schedule/{scheduleId}/delete")
    public String deleteSchedule(@PathVariable Long clubId, @PathVariable Long scheduleId) {
        scheduleRepository.deleteById(scheduleId);
        return "redirect:/club/" + clubId;
    }
// --------------- 여기 까지 ---------------------
}
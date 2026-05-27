package com.example.clubmatch.controller;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Comment; // 👈 (필수) Comment 엔티티 가져오기
import com.example.clubmatch.repository.ClubRepository;
import com.example.clubmatch.repository.CommentRepository; // 👈 (필수) Comment 저장소 가져오기
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping; // 이 부분 추가됨
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

@Controller
public class MainController {

    private final ClubRepository clubRepository;
    private final CommentRepository commentRepository; // 👈 ① 상단 추가: 댓글 저장소 변수 선언

    // 👈 ② 상단 수정: 생성자를 통해 댓글 저장소도 스프링으로부터 연결(주입)받도록 수정
    public MainController(ClubRepository clubRepository, CommentRepository commentRepository) {
        this.clubRepository = clubRepository;
        this.commentRepository = commentRepository;
    }
    // 1. 기존 메인 화면 출력 (최신 5개만 가져옴)
    @GetMapping("/")
    public String home(Model model) {
        List<Club> clubs = clubRepository.findTop5ByOrderByIdDesc();
        model.addAttribute("clubs", clubs);
        return "index";
    }

    // 전체 소모임 목록 화면 보여주기
// 변경된 전체 목록 조회 메서드
    @GetMapping("/club/list")
    public String clubList(Model model, @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable, String searchKeyword) { // 검색어 파라미터 추가
        Page<Club> clubs;
        // 1. 검색어가 없으면 기존처럼 전체 데이터를 페이징해서 가져옴
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            clubs = clubRepository.findAll(pageable);
        }
        // 2. 검색어가 있으면 이름이나 분야로 검색된 데이터만 페이징해서 가져옴
        else {
            clubs = clubRepository.findByNameContainingOrCategoryContaining(searchKeyword, searchKeyword, pageable);
        }
        model.addAttribute("clubs", clubs);
        model.addAttribute("searchKeyword", searchKeyword); // 화면의 검색창에 검색어를 그대로 남겨두기 위해 전달
        return "club-list";
    }

    // 2. 글쓰기 화면 보여주기 (GET)
    @GetMapping("/club/new")
    public String createClubForm() {
        return "create-club"; // create-club.html 파일을 찾아서 띄움
    }

    // 3. 작성된 데이터 DB에 저장하기 (POST)
    @PostMapping("/club/new")
    public String saveClub(Club club) {
        clubRepository.save(club); // 폼에서 넘어온 데이터를 DB에 저장
        return "redirect:/"; // 저장이 끝나면 다시 메인 화면("/")으로 강제 이동시킴
    }

    // 4. 상세보기 화면 보여주기 (GET)
    @GetMapping("/club/{id}")
    public String clubDetail(@PathVariable Long id, Model model) {
        // DB에서 id에 해당하는 글을 찾고, 만약 없으면 에러 메시지를 띄움
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));

        // 찾은 데이터를 화면에 넘겨줌
        model.addAttribute("club", club);
        return "club-detail"; // club-detail.html 파일을 띄움
    }
    // 5. 수정 화면 보여주기 (GET)
    @GetMapping("/club/edit/{id}")
    public String editClubForm(@PathVariable Long id, Model model) {
        // 수정할 데이터를 DB에서 먼저 찾습니다.
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 소모임을 찾을 수 없습니다. id=" + id));

        model.addAttribute("club", club); // 찾은 데이터를 화면에 넘겨줍니다.
        return "edit-club"; // edit-club.html 파일을 띄웁니다.
    }

    // 6. 변경된 데이터 저장하기 (POST)
    @PostMapping("/club/edit/{id}")
    public String updateClub(@PathVariable Long id, Club club) {
        // 전달받은 id를 객체에 세팅하여 JPA가 '수정'임을 인지하게 합니다.
        club.setId(id);
        clubRepository.save(club); // save()는 데이터가 있으면 수정(Update), 없으면 생성(Create)합니다.
        return "redirect:/club/" + id; // 수정한 글의 상세 페이지로 다시 이동합니다.
    }

    // 7. 데이터 삭제하기 (POST)
    @PostMapping("/club/delete/{id}")
    public String deleteClub(@PathVariable Long id) {
        // 해당 번호(ID)의 데이터를 삭제합니다.
        clubRepository.deleteById(id);
        // 삭제 후에는 목록이 있는 메인 화면으로 돌아갑니다.
        return "redirect:/";
    }

    // 8. 댓글 저장하기 (POST)
    @PostMapping("/club/{clubId}/comment")
    public String addComment(@PathVariable Long clubId, Comment comment) {
        Club club = clubRepository.findById(clubId).orElseThrow();
        comment.setClub(club); // 어떤 소모임에 달린 댓글인지 연결
        commentRepository.save(comment); // DB에 댓글 저장
        return "redirect:/club/" + clubId; // 저장이 끝나면 해당 상세 페이지로 새로고침
    }

    // 9. 댓글 삭제하기 (POST)
    @PostMapping("/club/{clubId}/comment/{commentId}/delete")
    public String deleteComment(@PathVariable Long clubId, @PathVariable Long commentId) {
        // 전달받은 댓글 번호(commentId)로 해당 댓글을 DB에서 삭제합니다.
        commentRepository.deleteById(commentId);

        // 삭제가 완료되면 원래 보던 소모임 상세 페이지로 새로고침(redirect) 합니다.
        return "redirect:/club/" + clubId;
    }
}

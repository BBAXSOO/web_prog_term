package com.example.clubmatch.controller;


import org.springframework.web.bind.annotation.PathVariable;
import com.example.clubmatch.entity.Club;
import com.example.clubmatch.repository.ClubRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping; // 이 부분 추가됨
import java.util.List;

@Controller
public class MainController {

    private final ClubRepository clubRepository;

    public MainController(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    // 1. 기존 메인 화면 출력 (최신 5개만 가져옴)
    @GetMapping("/")
    public String home(Model model) {
        List<Club> clubs = clubRepository.findTop5ByOrderByIdDesc();
        model.addAttribute("clubs", clubs);
        return "index";
    }

    // 전체 소모임 목록 화면 보여주기
    @GetMapping("/club/list")
    public String clubList(Model model) {
        List<Club> clubs = clubRepository.findAll(); // 모든 데이터를 가져옴
        model.addAttribute("clubs", clubs);
        return "club-list"; // club-list.html 파일을 띄움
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
}

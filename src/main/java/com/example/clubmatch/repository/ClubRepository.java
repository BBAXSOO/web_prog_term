package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findTop5ByOrderByIdDesc();
    List<Club> findByAuthor(Member author);

    // 💡 [기능 수정] 소모임 제목, 카테고리, 학과, 방장 닉네임, 방장 ID 전체를 아우르는 통합 검색 메서드로 확장합니다.
    Page<Club> findByTitleContainingOrCategoryContainingOrDepartmentContainingOrAuthorNicknameContainingOrAuthorUsernameContaining(
            String title, String category, String department, String nickname, String username, Pageable pageable
    );
}
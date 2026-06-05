package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
//
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findTop5ByOrderByIdDesc();
    List<Club> findByAuthor(Member author);
    Page<Club> findByAuthorUsernameContainingOrCategoryContaining(String username, String category, Pageable pageable);
}
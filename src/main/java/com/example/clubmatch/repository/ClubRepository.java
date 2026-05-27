package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Club;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findTop5ByOrderByIdDesc();

    // (새로 추가) 이름 또는 모집 분야에 검색어가 포함된 데이터를 페이징해서 찾는 메서드
    Page<Club> findByNameContainingOrCategoryContaining(String name, String category, Pageable pageable);
}
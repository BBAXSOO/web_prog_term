package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {
    // 가장 최근(Id가 가장 큰) 데이터 5개를 역순(Desc)으로 가져오는 메서드
    List<Club> findTop5ByOrderByIdDesc();
}
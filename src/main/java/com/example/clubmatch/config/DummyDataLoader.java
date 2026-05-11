package com.example.clubmatch.config;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.repository.ClubRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component // 스프링이 이 클래스를 관리하도록 등록
public class DummyDataLoader {
    private final ClubRepository clubRepository;

    public DummyDataLoader(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }
    @PostConstruct
    public void init() {
        if(clubRepository.count() == 0) {
            // for 반복문을 이용해 40개의 데이터를 자동 생성
            for (int i = 1; i <= 40; i++) {
                Club club = new Club();
                club.setName("학생" + i);
                club.setDepartment("컴퓨터공학과");
                club.setCategory("스터디");
                // 인원은 1~5명 사이로 무작위 배정되도록 간단한 연산 적용
                club.setMemberCount(String.valueOf((i % 5) + 1));
                club.setDescription("이것은 시스템 테스트를 위해 자동으로 생성된 " + i + "번째 소모임 모집 글입니다.");
                clubRepository.save(club);
            }
        }
    }
}
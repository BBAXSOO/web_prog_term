package com.example.clubmatch.service;

import com.example.clubmatch.entity.Club;
import com.example.clubmatch.entity.Member;
import com.example.clubmatch.repository.ClubRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final ClubRepository clubRepository;

    /**
     * [방법 A 정밀 고도화형] 유저의 기술과 소모임 요구 기술(requiredTech)을 단어 단위 배열로 쪼개 교차 채점
     */
    public List<MatchingResultDto> getTopMatches(Member member) {
        // 🌟 [버그 수정]: 안전하고 확실한 username 비교 방식으로 변경하여 내가 작성한 글을 정확하게 제외합니다.
        List<Club> openClubs = clubRepository.findAll().stream()
                .filter(club -> club.getStatus() == null || "RECRUITING".equals(club.getStatus()))
                // 💡 작성자가 존재하고, 그 작성자의 username(아이디)이 로그인한 유저의 username과 다를 때만 추천 리스트에 포함합니다.
                .filter(club -> club.getAuthor() == null || !club.getAuthor().getUsername().equals(member.getUsername()))
                .collect(Collectors.toList());

        List<MatchingResultDto> results = new ArrayList<>();

        // 💡 유저의 보유 기술 스택 문자열을 쉼표 기준으로 깔끔한 단어 배열로 파싱
        String[] userSkills = (member.getSkills() != null && !member.getSkills().trim().isEmpty())
                ? member.getSkills().split("\\s*,\\s*")
                : new String[0];

        // 2. 전체 루프 돌며 다각도 가중치 스코어 연산 가동
        for (Club club : openClubs) {
            int score = 0;
            List<String> matchReasons = new ArrayList<>();

            // [매칭 규칙 1순위] 관심 모집 분야(Category) 매칭 검증 (+40점) [요구사항 FR-12 반영]
            if (club.getCategory() != null && club.getCategory().equalsIgnoreCase(member.getCategory())) {
                score += 40;
                matchReasons.add("🎯 회원님의 관심 분야인 [" + member.getCategory() + "]와 일치하는 소모임입니다.");
            }

            // [매칭 규칙 2순위] 💡 [방법 A 고도화] 유저의 기술 단어 배열 vs 모임 요구 기술 단어 배열 정밀 대조 (+20점씩)
            if (userSkills.length > 0 && club.getRequiredTech() != null && !club.getRequiredTech().trim().isEmpty()) {
                // 소모임 요구 기술도 쉼표로 조각내어 배열화
                String[] clubSkills = club.getRequiredTech().split("\\s*,\\s*");
                int exactSkillMatchCount = 0;

                // 이중 루프 돌며 완벽히 겹치는 기술 단어 수 카운트 (교집합 연산)
                for (String uSkill : userSkills) {
                    for (String cSkill : clubSkills) {
                        if (uSkill.equalsIgnoreCase(cSkill)) {
                            score += 20; // 겹치는 기술 개당 20점씩 누적 부여 [요구사항 FR-12 반영]
                            exactSkillMatchCount++;
                        }
                    }
                }
                if (exactSkillMatchCount > 0) {
                    matchReasons.add("💻 회원님의 주력 스택과 소모임 요구 기술 중 [" + exactSkillMatchCount + "개] 스택이 정확히 일치합니다.");
                }
            }

            // [매칭 규칙 3순위] 소속 학과(Department) 매칭 검증 (+10점)
            if (club.getDepartment() != null && club.getDepartment().equalsIgnoreCase(member.getDepartment())) {
                score += 10;
                matchReasons.add("🎓 전공 학과([" + member.getDepartment() + "]) 선후배들이 함께 참여하는 모임입니다.");
            }

            // 점수가 획득된 타당한 매칭 대상 모임만 결과 바인딩 대상 편입
            if (score > 0) {
                results.add(new MatchingResultDto(club, score, matchReasons));
            }
        }

        // 3. 누적 가중치 점수가 가장 높은 상위 3개 소모임 정렬 컷트 오프 [요구사항 FR-12 반영]
        return results.stream()
                .sorted((r1, r2) -> Integer.compare(r2.getScore(), r1.getScore()))
                .limit(3)
                .collect(Collectors.toList());
    }

    @Getter
    public static class MatchingResultDto {
        private final Club club;
        private final int score;
        private final List<String> reasons;

        public MatchingResultDto(Club club, int score, List<String> reasons) {
            this.club = club;
            this.score = score;
            this.reasons = reasons;
        }
    }
}
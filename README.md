# 🤝 대학생 소모임 매칭 시스템 (Project Name)

## 프로젝트 소개
"함께할 친구가 없어서 프로젝트를 포기하는 일이 없도록!"
**대학생 소모임 매칭 시스템**은 혼자 하기 힘든 스터디, 프로젝트, 취미 활동을 함께할 최적의 팀원을 찾아주는 플랫폼입니다. 사용자의 기술 스택과 참여 가능 범위를 분석하여 개인에게 꼭 맞는 팀을 매칭해 줍니다.

## 팀원
| 이름 | 학번 | 역할 (Full-stack) |
|---|---|---|
| **이재혁** | 20210501 | 유저 관리 시스템 및 프로필 엔진 구현 |
| **황세현** | 20210491 | 모임 관리 시스템 및 매칭 알고리즘 구현 |

## 기술 스택
* **Language:** Java 17
* **Framework:** Spring Boot, Spring Data JPA
* **Database:** MySQL 8.0
* **Frontend:** HTML5, CSS3, JavaScript
* **Tools:** IntelliJ IDEA, VS Code, Git/GitHub

## 주요 기능
* **맞춤형 프로필 설정:** 본인의 주력 기술(Java, Python 등) 및 활동 가능 시간/장소 설정
* **스마트 매칭 시스템:** '매칭하기' 버튼 클릭 시, 설정된 조건과 가장 부합하는 팀 자동 추천
* **소모임 생성 및 지원:** 프로젝트/스터디 모임을 직접 개설하거나 원하는 모임에 지원
* **실시간 대시보드:** 현재 진행 중인 매칭 상태 및 팀원 모집 현황 확인

## 개발 방식
* **기능 중심 풀스택 개발:** 2인 팀의 효율성을 극대화하기 위해, 각자 담당한 기능의 UI 설계부터 백엔드 API 구현까지 전 과정을 책임지고 개발합니다.
* **통합 DB 설계:** 프로젝트 시작 전 공동으로 ERD를 설계하여 데이터 정합성을 유지합니다.
* **지속적 통합:** GitHub를 활용하여 수시로 코드를 공유하고 상호 코드 리뷰를 진행합니다.

## 실행 방법
```bash
# 1. 저장소 클론
git clone [repository-url]

# 2. 데이터베이스 설정
# src/main/resources/application.yml에서 DB 정보를 본인 환경에 맞게 수정

# 3. 프로젝트 빌드 및 실행
# IntelliJ IDEA에서 프로젝트 오픈 후 Application.java 실행 또는 터미널에서 아래 명령어 입력
./gradlew bootRun
```

## 프로젝트 구조
```text
src
 ├── main
 │    ├── java
 │    │    └── com.matching.app
 │    │         ├── user        (유저 및 프로필 관련 - 이재혁)
 │    │         ├── club        (모임 및 매칭 관련 - 황세현)
 │    │         └── common      (공통 보안 및 설정)
 │    └── resources
 │         ├── static           (CSS, JS, Images)
 │         └── templates        (HTML 화면)
 └── test
```

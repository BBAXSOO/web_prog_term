# Feature Implementation

## 1. 기능적 요구사항 분석 및 정리
| 요구사항 번호 | 간단 설명 | 관련 소스 | 구현 여부 |
| --- | --- | --- | --- |
| FR-01 | 회원가입 | src/main/java/com.example.clubmatch/controller/MemberController.java | &#x2705; 완성 |
| FR-02 | 로그인/로그아웃 | src/main/resources/templates/login.html | &#x2705; 완성 |
| FR-03 | 프로필 등록 | src/main/java/com.example.clubmatch/entity/Member.java | &#x2705; 완성 |
| FR-04 | 프로필 수정 | src/main/java/com.example.clubmatch/controller/ProfileController.java | &#x2705; 완성 |
| FR-05 | 마이페이지 조회 | src/main/java/com.example.clubmatch/controller/MainController.java | &#x2705; 완성 |
| FR-06 | 소모임 개설 | src/main/java/com.example.clubmatch/controller/ClubController.java | &#x2705; 완성 |
| FR-07 | 소모임 목록 및 검색 | src/main/java/com.example.clubmatch/controller/ClubController.java | &#x2705; 완성 |
| FR-08 | 소모임 상세 조회 | src/main/java/com.example.clubmatch/controller/ClubController.java | &#x2705; 완성 |
| FR-09 | 모임 가입 신청 | src/main/java/com.example.clubmatch/controller/ClubController.java | &#x2705; 완성 |
| FR-10 | 가입 승인/거절 | src/main/java/com.example.clubmatch/controller/ClubController.java | &#x2705; 완성 |
| FR-11 | 스마트 매칭 요청 | src/main/java/com.example.clubmatch/controller/RecommendationController.java | &#x2705; 완성 |
| FR-12 | 스마트 매칭 알고리즘 | src/main/java/com.example.clubmatch/controller/RecommendationController.java | &#x2705; 완성 |
| FR-13 | 매칭 결과 제공 | src/main/java/com.example.clubmatch/controller/RecommendationController.java | &#x2705; 완성 |
| FR-14 | 대시보드 알림 | src/main/java/com.example.clubmatch/entity/Notification.java | &#x1F536; 부분완성 |
| FR-15 | 시간표 생성 | src/main/java/com.example.clubmatch/controller/TimetableController.java, src/main/java/com.example.clubmatch/model/Schedule.java | &#x2705; 완성 |

## 3.2 구현 내용 설명

FR -01:  회원가입
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/MemberController.java
- 설명: 회원가입 기능은 사용자가 이메일, 비밀번호, 이름 등의 정보를 입력하여 회원으로 등록하는 기능. 입력된 정보를 데이터베이스에 저장.

FR -02: 로그인/로그아웃
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/resources/templates/login.html
- 설명: 로그인 기능은 사용자가 이메일과 비밀번호를 입력하여 인증하는 기능. 인증이 성공하면 세션을 유지

FR -03: 프로필 등록
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/entity/Member.java
- 설명: 클래스에 전공, 학번, 사용자의 관심사 및 기술 스택을 저장할 수 있게 구성하여 데이터베이스 테이블과 매핑되도록 구현. 

FR -04: 프로필 수정
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ProfileController.java
- 설명 : 회원의 정보를 불러와 HTML 폼에 표시하고, 사용자가 수정한 전공이나 기술 스택 데이터를 전달 받아 데이터베이스에 업데이트 하도록 구현.

FR -05: 마이페이지 조회
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/MainController.java
- 설명: 로그인된 사용자의 인증 정보를 식별하고, 해당 회원의 프로필 정보와 가입 신청 내역, 개설한 소모임 목록 등을 데이터베이스를 조회하여 마이페이지 화면에 통합적으로 출력.

FR -06: 소모임 개설
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ClubController.java
- 설명: POST 요청을 통해 소모임 생성 데이터를 전달받으며, author 필드에 현재 로그인한 사용자를 자동으로 매핑, 생성 시점의 모임 상태를 '모집 중'으로 초기화하여 데이터베이스에 저장.

FR -07: 소모임 목록 및 검색
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ClubController.java
- 설명: Spring Data JPA의 Pageable 인터페이스를 활용하여 소모임 목록의 페이징 처리를 구현, 검색어가 주어질 경우, 작성자 닉네임이나 모집 분야에 해당 키워드가 포함된 게시글만 필터링하여 반환하도록 구현.

FR -08: 소모임 상세 조회
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ClubController.java
- 설명: 소모임의 ID값을 받아 상세 정보를 렌더링, 등록된 요구 기술 스택은 쉼표로 분리하여 출력. 로그인 유저와 작성자를 대조하여 방장에게만 가입 신청자 관리 UJ가 노출되도록 권한 처리.

FR -09: 모임 가입 신청
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ClubController.java
- 설명: 사용자가 작성한 자기소개 내용과 함께 모임 가입 신청 데이터를 생성하여 저장, 데이터 저장 후 해당 소모임 방장에게 가입 신청이 도착했다는 알림 전송.

FR -10: 가입 승인/거절
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/ClubController.java
- 설명: 방장의 수락/거절 요청에 따라 신청 데이터 상태를 변경하고 지원자에게 알림을 전송하도록 구현.

FR -11: 스마트 매칭 요청
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/RecommendationController.java
- 설명: 로그인된 사용자가 별도의 추천 매칭 탭을 통해 스마트 매칭을 사용할 수 있도록 구현.

FR -12: 스마트 매칭 알고리즘
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/RecommendationController.java
- 설명: 사용자 프로필에 등록한 관심사와 기술 스택의 점수를 부여하여, 키워드가 일치할 때 마다 점수를 계산하는 방식.

FR -13: 매칭 결과 제공
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/RecommendationController.java
- 설명: 계산된 적합도 점수를 기준으로 전체 모임을 내림차순으로 정렬하여 상위 3개의 모임만을 출력한다.

FR -14: 대시보드 알림
- 구현 여부 : &#x1F536; 부분완성
- 관련 소스: src/main/java/com.example.clubmatch/entity/Notification.java
- 설명: 가입 신청 및 결과 전송 시 발생하는 데이터를 기록한다. 부트스트랩의 오프캔버스 UI를 사용하여 페이지 이동 없이 알림을 확인 할 수 있도록 구현. -> 다양한 알람을 구현하면 좋았것 같은 아쉬움과 알람 과정 중 발생하는 기존 기능 오류의 한계점.

FR -15: 시간표 생성
- 구현 여부 : &#x2705; 완성
- 관련 소스: src/main/java/com.example.clubmatch/controller/TimetableController.java 및 Schedule.java
- 설명: 시작/종료 시간 데이트 타입을 갖춘 Schedule 엔티티를 구현. 사용자가 입력한 시간 정보를 DB에 저장하고, 시간표 화면에서 등록할 수 있다.
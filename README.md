# 명언 앱 (Wise Saying App)

## 프로젝트 개요
Java로 구현된 명언 관리 애플리케이션입니다. Controller-Service-Repository 패턴을 사용하여 구현되었습니다.

## 기능
- **등록**: 새로운 명언 추가
- **목록**: 저장된 명언 목록 조회
- **삭제**: 특정 명언 삭제
- **수정**: 기존 명언 내용/작가 수정
- **검색**: 명언 내용 또는 작가명으로 검색
- **페이징**: 페이지 단위로 명언 목록 조회
- **빌드**: 모든 명언을 data.json 파일로 내보내기
- **샘플데이터**: 테스트용 샘플 데이터 생성

## 프로젝트 구조
```
src/main/java/com/ll/wiseSaying/
├── Main.java                    # 애플리케이션 진입점
├── App.java                     # 사용자 입력 처리 및 명령어 라우팅
├── WiseSayingController.java    # 사용자 요청 처리 및 응답
├── WiseSayingService.java       # 비즈니스 로직
├── WiseSayingRepository.java    # 데이터 접근 계층
└── WiseSaying.java             # 명언 엔티티

src/test/java/com/ll/wiseSaying/
└── WiseSayingAppTest.java      # JUnit 테스트
```

## 사용법

### 기본 명령어
- `등록`: 새로운 명언 등록
- `목록`: 모든 명언 조회
- `종료`: 애플리케이션 종료

### 고급 명령어
- `삭제?id=번호`: 특정 번호의 명언 삭제
- `수정?id=번호`: 특정 번호의 명언 수정
- `목록?keywordType=content&keyword=검색어`: 내용으로 검색
- `목록?keywordType=author&keyword=검색어`: 작가명으로 검색
- `목록?page=페이지번호`: 페이징으로 목록 조회
- `빌드`: data.json 파일 생성
- `샘플데이터`: 테스트용 데이터 생성

## 실행 방법

### 컴파일 및 실행
```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.ll.wiseSaying.Main"
```

### 테스트 실행
```bash
mvn test
```

## 데이터 저장
- 각 명언은 `db/wiseSaying/{번호}.json` 파일로 개별 저장
- 마지막 ID는 `db/wiseSaying/lastId.txt`에 저장
- `data.json` 파일로 모든 명언을 JSON 형태로 내보내기 가능

## 요구사항 구현 현황
- ✅ 1단계: 종료 기능
- ✅ 2단계: 등록 기능
- ✅ 3단계: 등록시 생성된 명언번호 노출
- ✅ 4단계: 등록할때 마다 생성되는 명언번호가 증가
- ✅ 5단계: 목록 기능
- ✅ 6단계: 명언삭제 기능
- ✅ 7단계: 존재하지 않는 명언삭제에 대한 예외처리
- ✅ 8단계: 명언수정 기능
- ✅ 9단계: 파일을 통한 영속성
- ✅ 10단계: data.json 빌드 기능
- ✅ 11단계: Controller, Service, Repository 구조 도입
- ✅ 12단계: TDD 적용 (JUnit 사용)
- ✅ 13단계: 검색 기능
- ✅ 14단계: 페이징 기능

## 기술 스택
- Java 11
- Maven
- JUnit 5
- 파일 기반 데이터베이스 (JSON)
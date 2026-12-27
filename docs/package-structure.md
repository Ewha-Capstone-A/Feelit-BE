# Backend Package Structure

Feelit 백엔드는 도메인 중심 구조(Package by Feature)를 사용한다.

## 1. Domain

| Package         | Description                     |
| --------------- | ------------------------------- |
| auth            | 사용자 인증 및 로그인           |
| user            | 사용자 계정 관리                |
| consumptiontest | 소비 성향 테스트 및 결과 관리   |
| catalog         | 소비 카테고리 및 소비 이유 관리 |
| basket          | 장바구니 및 소비 의사결정 지원  |
| consumption     | 소비 기록 관리                  |
| review          | 소비 만족도 평가 및 회고 관리   |
| analysis        | 소비 통계 및 인사이트           |
| notification    | 알림 일정 및 발송 관리          |

## 2. Global

| Package   | Description            |
| --------- | ---------------------- |
| config    | 전역 설정              |
| security  | 인증 및 접근 권한 관리 |
| exception | 전역 예외 처리         |
| response  | 공통 API 응답 형식     |
| entity    | 공통 Entity            |

## 3. Integration

| Package | Description           |
| ------- | --------------------- |
| ai      | AI 서버 연동          |
| storage | 외부 파일 저장소 연동 |
| mail    | 이메일 서비스 연동    |
| push    | 웹 푸시 서비스 연동   |

## 4. Domain Package Structure

각 도메인은 필요한 계층을 선택하여 구성한다.

- controller: API 요청 및 응답 처리
- service: 비즈니스 로직 처리
- repository: 데이터베이스 접근
- entity: 데이터 모델 및 JPA Entity
- dto/request: API 요청 데이터
- dto/response: API 응답 데이터

## 5. Design Principles

- 도메인별 책임을 명확히 구분한다.
- Controller는 비즈니스 로직을 직접 처리하지 않는다.
- Entity를 API 응답으로 직접 반환하지 않는다.
- 공통 기능은 global에서 관리한다.
- 외부 시스템 연동은 integration에서 관리한다.
- 불필요한 패키지 및 클래스는 미리 생성하지 않는다.

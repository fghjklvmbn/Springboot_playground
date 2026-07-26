# Spring Boot Playground

GitHub 계정에 흩어져 있던 Spring Boot 프로젝트를 한곳에서 살펴보고 실행할 수 있도록 정리한 모노레포입니다.

## 프로젝트 구성

| 경로 | 원본 저장소 | Spring Boot | 설명 |
| --- | --- | --- | --- |
| `projects/wonderland_backend` | `fghjklvmbn/wonderland_backend` (`main`) | 3.4.5 / Java 17 | Wonderland 백엔드 API, JPA/MySQL, OCI Object Storage 연동 |
| `projects/test_my` | `fghjklvmbn/test_my` (`main`, 원본의 `test/`) | 3.3.0 / Java 17 | Spring Security와 Thymeleaf 로그인 예제 |
| `projects/test_spring/basicexample` | `fghjklvmbn/test_spring` (`main`) | 2.7.14 | REST/Actuator/Swagger 기본 예제 |
| `projects/test_spring/demo_park` | `fghjklvmbn/test_spring` (`main`) | 3.3.5 / Java 17 | 간단한 Spring Web 예제 |

원본 저장소의 Git 이력은 중첩하지 않고 소스만 가져왔습니다. 컴파일 결과물과 IDE 임시 파일도 제외했습니다.

## 실행 방법

각 프로젝트 디렉터리에서 Maven Wrapper를 사용합니다.

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

원본에 Maven Wrapper가 없던 `basicexample`에도 동일한 실행 방식을 사용할 수 있도록 Wrapper를 추가했습니다.

## Wonderland 설정

`wonderland_backend`의 데이터베이스와 OCI 설정은 저장소에 비밀번호나 개인키를 넣지 않도록 환경변수로 분리했습니다. 자세한 내용은 [`projects/wonderland_backend/README.md`](projects/wonderland_backend/README.md)를 참고하세요.

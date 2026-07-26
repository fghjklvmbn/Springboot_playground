# Wonderland Backend

Wonderland 서비스의 Spring Boot 백엔드입니다.

## 요구 사항

- Java 17
- MySQL
- OCI Object Storage를 사용하는 경우 로컬 OCI 설정

## 환경변수

| 변수 | 필수 여부 | 기본값 |
| --- | --- | --- |
| `DB_URL` | 선택 | 로컬 `wonderland` MySQL 데이터베이스 |
| `DB_USERNAME` | 선택 | `wonderland` |
| `DB_PASSWORD` | 필수 | 없음 |
| `OCI_REGION` | 선택 | `ap-chuncheon-1` |
| `OCI_NAMESPACE` | OCI 사용 시 필수 | 없음 |
| `OCI_BUCKET` | OCI 사용 시 필수 | 없음 |

`.env.example`을 참고해 실행 환경에 값을 설정하세요. Spring Boot가 `.env` 파일을 자동으로 읽지는 않으므로, 셸이나 IDE 실행 구성에서 환경변수를 등록해야 합니다.

OCI 인증 파일은 `.oci/README.md`의 안내에 따라 로컬에만 보관하세요.

## 실행

```powershell
.\mvnw.cmd spring-boot:run
```

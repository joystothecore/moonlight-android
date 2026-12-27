# NYX 진행 기록

[로드맵](NYX_ROADMAP.md) · [기능별 개발 계획](NYX_FORK_PLAN.md)

## 2026-12-27 · 3단계 환경과 앱 독립화

### 저장소

- 개인 포크 origin은 joystothecore/moonlight-android, 원본 upstream은 ClassicOldSong/moonlight-android다. GitHub 기본 브랜치 moonlight-noir와 저장소 이름은 유지했다.
- 기준 c5cf27f4에서 로컬 nyx/develop을 분기했다. 701ad400은 계획과 로드맵, bbf4cfba는 앱 분리 작업이다. 다음 기능은 nyx/develop에서 작업별 브랜치로 분리한다. 원격 푸시와 배포는 하지 않았다.
- 기존 docs/ARTEMIS_FORK_PLAN.md는 로컬 원본으로 보존했다. 이후 NYX 문서를 기준으로 삼는다.

### 앱 식별자

| 비루트 앱 | 앱 ID | 런처 표시명 |
|---|---|---|
| 원본 정식판 | com.limelight.noir | Artemis |
| 원본 디버그판 | com.limelight.noirdebug | Diana |
| NYX 정식판 | io.github.joystothecore.nyx | NYX |
| NYX 디버그판 | io.github.joystothecore.nyx.debug | NYX Debug |

설치 ID와 런처 이름만 분리하고 Java 네임스페이스 com.limelight와 네이티브 바인딩은 유지했다. 루트 변형은 별도 .root ID를 사용하며 이번 빌드 대상에서 제외했다. 전용 배포처가 생기기 전까지 기존 Artemis 릴리스와 Obtainium 등록 링크 두 개는 제외했다. 기존 아이콘, 도움말과 원본 출처는 유지했다. art:// 링크는 두 앱이 함께 처리할 수 있어 앱 선택창이 나타날 수 있다.

### 재현 환경

- Windows, JBR 21.0.11, Gradle 8.13, Android Gradle Plugin 8.13.0, SDK 36, NDK 27.0.12077973. 네이티브 서브모듈은 moonlight-common-c c9994368, enet 115a10ba다.
- 기존 APK와 작업 파일을 보존하기 위해 C:\workspace\nyx-stage3 아래 base와 nyx를 각각 빌드했다. 한글 경로에서 직접 빌드한 결과는 미검증이다.
- 재빌드 시 JBR 21을 JAVA_HOME에 지정하고 Android SDK 경로와 두 서브모듈을 준비한다. 이 PC에서는 기본 디버그 키 디렉터리의 쓰기 검사에 실패해 별도 로컬 디버그 키와 Gradle 초기화 스크립트로 서명했다. 후속 테스트 APK를 같은 서명으로 만들려면 아래 경로의 nyx-debug.keystore와 sign.gradle을 보존한다. 디버그 전용 키는 저장소에 넣지 않는다.
- 작업 사본 루트에서 실행할 Gradle 작업은 다음과 같다.

```powershell
$env:ANDROID_USER_HOME = 'C:\workspace\nyx-stage3\android'
.\gradlew.bat -I C:\workspace\nyx-stage3\sign.gradle :app:assembleNonRoot_gameDebug :app:processNonRoot_gameReleaseMainManifest
```

### 검증 결과

- 기준 빌드와 NYX 모두 성공했다. 두 앱의 정식판과 디버그판 매니페스트에서 각각 앱 ID 1개, 공급자 주소 3개, 선언 권한 1개씩 총 20개 식별자에 중복이 없었다. 정식판은 매니페스트만 생성했다.
- 디버그 APK 총 8개의 앱 ID, 표시명, 실행 액티비티 선언, ABI, zipalign 4바이트 정렬, apksigner 검증이 통과했다. 원본과 NYX 모두 META-INF의 일부 항목에 JAR 서명 경고가 있었다. NYX ARM64는 v1 및 v2 서명을 확인했다.
- ADB 연결 기기 0대. 에뮬레이터 가속 장치 접근도 불가했다. 실기기 동시 설치, 앱 실행, 페어링과 입력·오디오 검증은 남아 있다. 단위 테스트는 실행하지 않았다.
- 다음 단계에서는 기기 ABI를 확인하고 NYX Debug를 기존 앱과 함께 설치한다. 두 앱의 실행과 별도 페어링을 확인한 다음 폴리오 입력 진단으로 넘어간다. 문제가 생기면 기존 앱으로 돌아간다. 데이터 삭제나 서명 불일치 시 강제 재설치는 하지 않는다.

### NYX 디버그 APK

출력 폴더는 C:\workspace\nyx-stage3\nyx\app\build\outputs\apk\nonRoot_game\debug 이다.

| ABI | SHA-256 |
|---|---|
| arm64-v8a | 6E293AC9523E2063E865A27DA37817C54283CE40F0594B870CDA1F2DAFB74D8A |
| armeabi-v7a | 18E963D21382D2F94E41B95D5F9A078F95CDE6683AF0DFE7D94990D893648BE7 |
| x86_64 | 511E56BFABF68ADBBD8DECE0E311EB19D1CC6ED2DA7500B3F196131C3DBDB04A |
| x86 | 60A058CD49880732EDE7AAE6525CC7049C2F2001E9F6B45C7878620DFC28D25D |

## 2026-12-28 · 4단계 진단 빌드

3단계 기록 이후 GitHub 반영 시 커밋이 재생성됐다. nyx/develop 기준 8aeec5fe에 협업 규칙 12b8517a를 등록했다. 로컬 feat/nyx-input-diagnostics에서 [담당별 지시서](NYX_STAGE4_TASKS.md) e605649c, 구현 fa38cc72 순으로 진행했다.

- [실기기 시험 절차](NYX_STAGE4_TEST.md)를 사용한다. 디버그판에서 일회용 캐시 표시 파일과 DEBUG 태그가 모두 있어야 새 스트림 진입 시 시작한다. 최대 60초, 400행이다. 입력 문자열이나 장치 ID는 출력하지 않는다. 한영키가 허용 목록 밖의 키로 인식되면 진단에 나타나지 않을 수 있다.
- 독립 검토 후 비캡처 절대 위치 경로를 추가했고, 전역 로그 설정만으로 활성화되지 않도록 수정했다. 상대축과 터치 경로 집계는 실제 장치 종류를 확정하지 않는다. 오디오 요청값만 관찰하며 실제 재생 위치는 별도 확인한다.
- 임시 Java 모의 환경에서 350개 키 코드 필터, 반복 제한, 포인터 집계, 일회용 조건, 시간·행 제한과 비활성화 검사를 통과했다. 정식판은 모의 플래그와 매니페스트만 검사했다. 실제 Android 단위 테스트와 UI 시험은 미실시다.
- 3단계와 같은 도구 및 키로 비루트 디버그 빌드 성공. APK 4종의 패키지, 표시명, 런처 선언, ABI, 정렬, 서명 검증과 3단계 서명 인증서 일치 확인. 기존 리소스 형식과 Gradle 사용 중단 경고가 있다.
- ADB 기기 0대. 동시 설치, 페어링, 두 키보드 비교, 트랙패드와 오인페 실측은 남아 있다. 시험 종료 시 지침에 따라 INFO로 복구하고 스트림을 닫는다. 기존 앱은 삭제하지 않는다.
- APK 위치는 C:\workspace\nyx-stage4\nyx\app\build\outputs\apk\nonRoot_game\debug 이다.

| ABI | SHA-256 |
|---|---|
| arm64-v8a | ED1CF1545108F85241F8272AEB6CA5C886F82664C56C9E63D903597B3DAE17A9 |
| armeabi-v7a | 36D30923564D77447FC1BBDB07EA68C3F6D0F4FE859BABA2C8B60BE80F5A9B65 |
| x86_64 | 39ACA05B6220422BC25B65C8A03B5A061A00AF80606D6A496D5965BC97D501AD |
| x86 | 8E1BBFFFE5F76573DC68FA960F195BD8897781A859884FE9333EFEEA48DB6402 |

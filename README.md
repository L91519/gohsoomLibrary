# gohsoomLibrary

여러 프로젝트에서 재사용할 수 있는 Android 라이브러리 모음.
로직만 제공하고, UI는 각 프로젝트에서 직접 구성.

## Modules

### auth
Firebase Authentication + 로컬 캐싱 로직

- `FirebaseAuthManager` - Firebase 이메일/소셜 로그인, 상태 관리
- `LocalAuthStore` - DataStore 기반 유저 정보 로컬 캐싱
- `AuthErrorMapper` - Firebase 에러 → 사용자 메시지 변환
- `User`, `AuthProvider`, `AuthState` - 공통 모델

#### 사용 예시

```kotlin
// 1. 초기화
val authManager = FirebaseAuthManager()
val localStore = LocalAuthStore(context)

// 2. 로그인
val result = authManager.signInWithEmail(email, password)
result.onSuccess { user ->
    localStore.saveUser(user)  // 로컬 캐싱
}

// 3. 상태 관찰
authManager.authState.collect { state ->
    when (state) {
        is AuthState.LoggedIn -> { /* 로그인 됨 */ }
        is AuthState.LoggedOut -> { /* 로그아웃 */ }
        is AuthState.Loading -> { /* 로딩 중 */ }
        is AuthState.Error -> { /* 에러: state.message */ }
    }
}

// 4. 에러 메시지
val message = AuthErrorMapper.getMessage(exception)
```

## Setup

### 1. settings.gradle.kts에 JitPack 추가

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 2. dependency 추가

```kotlin
// app/build.gradle.kts
dependencies {
    // 특정 버전 (태그)
    implementation("com.github.L91519.gohsoomLibrary:auth:v0.1.0")

    // 최신 main 브랜치 (개발 중)
    implementation("com.github.L91519.gohsoomLibrary:auth:main-SNAPSHOT")
}
```

### SOP와 CORS에 대한 이해

---

### **SOP (Same-Origin Policy)**

- **정의**: 같은 출처(Same-Origin)에서만 리소스를 공유할 수 있도록 제한하는 보안 정책.
- **등장 배경**:
    1. 브라우저 환경에서 클라이언트 애플리케이션이 보안에 취약.
    2. 다른 출처 간의 통신이 무제한으로 허용되면 **CSRF**나 **XSS**와 같은 공격이 발생하기 쉬움.
- **구성 요소(Origin)**:
    1. **Protocol (스킴)**: 예) `http`, `https`
    2. **Host (호스트)**: 예) `example.com`
    3. **Port (포트)**: 예) `:80`, `:443`위 3가지가 동일해야 같은 출처로 간주.
        
        ![image.png](https://www.notion.so/image/https%3A%2F%2Fprod-files-secure.s3.us-west-2.amazonaws.com%2F73e5bb40-3084-4978-9c5c-4c6f659c9561%2F723eef82-d07f-444c-8200-d5fdf3d1c160%2Fimage.png?table=block&id=17b14c3f-a26e-8093-9618-ea112a235be9&spaceId=73e5bb40-3084-4978-9c5c-4c6f659c9561&width=2000&userId=622e8ac6-8100-4f16-b6f6-956af1935309&cache=v2)
        

---

### **CORS (Cross-Origin Resource Sharing)**

- **정의**: 교차 출처(Cross-Origin) 간의 리소스 공유를 보안 정책 안에서 허용하기 위한 규칙.
- **필요성**:
    1. 개발 시 다른 출처의 API 또는 리소스를 사용하는 경우가 많음.
    2. 보안을 유지하면서 SOP의 불편함을 해결하기 위함.
        
        ![image.png](https://www.notion.so/image/https%3A%2F%2Fprod-files-secure.s3.us-west-2.amazonaws.com%2F73e5bb40-3084-4978-9c5c-4c6f659c9561%2Fa79144e1-f50e-4e77-9647-82eb864b6629%2Fimage.png?table=block&id=17b14c3f-a26e-8049-90e7-dd13c6bf2aea&spaceId=73e5bb40-3084-4978-9c5c-4c6f659c9561&width=2000&userId=622e8ac6-8100-4f16-b6f6-956af1935309&cache=v2)
        

---

### **CORS 동작 방식**

### **CORS 검사 시점**

- 출처 비교 로직은 브라우저 스펙에 따라 동작.
- **요청의 흐름**:
    1. 브라우저가 요청 헤더에 `Origin` 정보를 포함.
    2. 서버는 응답 헤더에 `Access-Control-Allow-Origin` 값을 내려줌.
    3. 브라우저가 이 값과 자신의 `Origin`을 비교하여 유효성 판단.

---

### **CORS 동작 시나리오**

1. **Simple Request**
    - 조건:
        - 요청 메소드: `GET`, `HEAD`, `POST` 중 하나.
        - 헤더: `Accept`, `Content-Type`(제한된 타입) 등.
    - 특징: 브라우저가 별도의 사전 요청 없이 본 요청을 바로 수행.
        
        ![image.png](https://www.notion.so/image/https%3A%2F%2Fprod-files-secure.s3.us-west-2.amazonaws.com%2F73e5bb40-3084-4978-9c5c-4c6f659c9561%2F8470316e-02f4-4310-812c-d59d2ffea406%2Fimage.png?table=block&id=17b14c3f-a26e-80f2-a5c0-ecc9e8c1daa3&spaceId=73e5bb40-3084-4978-9c5c-4c6f659c9561&width=2000&userId=622e8ac6-8100-4f16-b6f6-956af1935309&cache=v2)
        
2. **Preflight Request**
    - 조건:
        - 요청 메소드가 `GET`, `HEAD`, `POST` 외의 메소드 사용.
        - 커스텀 헤더 또는 인증 헤더 사용.
    - 특징:
        1. 브라우저가 본 요청 전에 `OPTIONS` 메소드로 사전 요청 전송.
        2. 서버가 응답 헤더(`Access-Control-Allow-*`)로 허용 조건 전달.
        3. 브라우저가 조건을 확인 후 본 요청 수행.
    - **헤더 예시**:
        
        ```mathematica
        Access-Control-Allow-Origin: https://example.com
        Access-Control-Allow-Methods: POST, GET, OPTIONS
        Access-Control-Allow-Headers: Content-Type, Authorization
        Access-Control-Max-Age: 86400
        ```
        
        ![image.png](https://www.notion.so/image/https%3A%2F%2Fprod-files-secure.s3.us-west-2.amazonaws.com%2F73e5bb40-3084-4978-9c5c-4c6f659c9561%2F2a190d00-a98f-40fe-8b34-d0f8a0b92de4%2Fimage.png?table=block&id=17b14c3f-a26e-8029-a8a5-fa49a7c2f131&spaceId=73e5bb40-3084-4978-9c5c-4c6f659c9561&width=2000&userId=622e8ac6-8100-4f16-b6f6-956af1935309&cache=v2)
        
        > **근데 왜 Postman은 CORS에 안 걸리지?**
        > 
        > 
        > preflight request 조건에 해당되는 경우지만, preflight request를 보내지 않는 경우도 있다. 
        > **우선 브라우저를 쓰지 않으면 보내지 않는데, 앞서 말했듯이 origin이 다른지 판단하는 것은 브라우저 스펙이기 때문.**
        > 그래서 Postman과 같은 기능을 사용하면 json 형태든, POST로 보내든 CORS 문제가 발생하지 않는다.
        > 
        
3. **Credential Request**
    - 특징: 쿠키, 토큰 등 인증 정보 포함 요청.
    - 조건:
        1. `Access-Control-Allow-Origin`에 명시적 URL 필요 (`` 불가).
        2. 응답 헤더에 `Access-Control-Allow-Credentials: true` 필요.

---

### **CORS 에러 해결 방법**

### 1. **Access-Control-Allow-Origin 세팅**

- 서버에서 응답 헤더에 허용 출처 명시.
    - 예) `Access-Control-Allow-Origin: https://example.com`
- **주의**: `` 사용 시 모든 출처 허용 → 보안 문제 발생 가능.

### 2. **Reverse Proxy 설정**

- 개발 환경에서 **Webpack Dev Server**를 사용해 프록시 설정.
    - 예)
        
        ```jsx
        devServer: {
          proxy: {
            "/api": {
              target: "https://api.example.com",
              changeOrigin: true,
            },
          },
        }
        ```
        

### 3. **Credentials 옵션 처리**

- 요청 시 `credentials` 옵션을 설정하여 인증 정보 포함 여부 지정.
    - 예)
        
        ```jsx
        fetch("https://example.com/api", {
          method: "GET",
          credentials: "include",
        });
        ```
        

---

### **CORS 관련 주요 포인트**

1. **Postman은 CORS 정책 무시**:
    - 브라우저가 아닌 환경에서는 적용되지 않음.
2. **Preflight 캐싱**:
    - 서버에서 `Access-Control-Max-Age` 설정으로 효율 개선 가능.
3. **응답 헤더 유효성 중요**:
    - 응답 상태 코드가 200이어도 헤더가 유효하지 않으면 CORS 에러 발생.

---

### **CORS의 필요성과 역할**

- **필요성**:
    1. 보안 유지.
    2. 교차 출처 간의 리소스 공유를 제어.
- **역할**:
    1. SOP의 불편함 해소.
    2. 안전한 데이터 교환 환경 제공.
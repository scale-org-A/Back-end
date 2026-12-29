### **🔹 1. 환경 설정 준비**

### **1.1 Docker 설치**

- Windows: [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/)

### **1.2 Redis 실행**

```bash
docker run -d --name redis -p 6380:6379 redis:7
```

---

### **🔹 2. 필수 소프트웨어 설치**

### **2.1 Redis 설치 (Windows)**

> Windows 사용자는 기본적으로 Redis를 WSL2 + Docker 환경에서 실행하는 것이 권장됨.
> 
> 
> 만약 직접 설치하려면 [Redis 공식 저장소](https://github.com/microsoftarchive/redis/releases)에서 다운로드.
> 

### **2.2 Node.js 및 Chocolatey 설치**

### **Node.js 설치**

- 최신 LTS 버전 다운로드: [Node.js 공식 홈페이지](https://nodejs.org/ko/download)
- 설치 확인:
    
    ```bash
    node -v
    npm -v
    ```
    

### **Chocolatey 설치 (Windows)**

**PowerShell(관리자 권한) 실행 후 아래 명령어 입력**

```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force;
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072;
iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

```

설치 확인:

```bash
choco --version
```

### **2.3 Chocolatey를 이용한 FFmpeg 설치**

```bash
choco install ffmpeg
```

---

### **🔹 3. 프로젝트 클론 및 설정**

```bash
git clone https://lab.ssafy.com/s12-webmobile2-sub1/S12P11A305.git
```

---

### **🔹 4. 백엔드 (Spring Boot) 설정**

1. **IntelliJ에서 프로젝트 열기**
    - `S12P11A305/Back` 폴더 선택
2. 환경 변수 파일 생성 (`.env`)
    
    ```
    ANDANTE_DEFAULT_IMG_URL=https://andante.s3.ap-southeast-2.amazonaws.com/system/image/profile/default.jpeg
    NAVER_DEFAULT_IMG_URL=https://ssl.pstatic.net/static/pwe/address/img_profile.png

    # MySQL connection
    DB_URL=jdbc:mysql://<MySQL 서버 주소>:<포트>/<데이터베이스명>?useSSL=false&serverTimezone=UTC
    DB_USERNAME=<MySQL 사용자명>
    DB_PASSWORD=<MySQL 비밀번호>
    DB_DRIVER=com.mysql.cj.jdbc.Driver

    # OAUTH2
    NAVER_CLIENT_ID=<네이버 API 클라이언트 ID>
    NAVER_CLIENT_SECRET=<네이버 API 클라이언트 시크릿 키>
    KAKAO_CLIENT_ID=<카카오 API 클라이언트 ID>
    KAKAO_REDIRECT_URI=http://localhost:5173/auth/login/kakao

    # JWT
    JWT_SECRET=<JWT 토큰 암호화 키 (Base64 인코딩된 값)>
    JWT_EXPIRE_SEC=7200  # 토큰 만료 시간 (초)

    # Redis
    REDIS_HOST=localhost
    REDIS_PORT=6379

    # Redis Stream (Message Queue)
    REDIS_STREAM_HOST=localhost
    REDIS_STREAM_PORT=6380

    # AWS
    AWS_ACCESS_KEY=<AWS 액세스 키>
    AWS_SECRET_KEY=<AWS 시크릿 키>
    AWS_S3_BUCKET=<AWS S3 버킷 이름>

    ```
    
3. **Gradle 설정**
    - `IntelliJ Settings → Build, Execution, Deployment → Gradle → Gradle JVM을 Java 17로 설정`
4. **Run / Debug Configurations 설정**
    - `Edit Configurations → Active profiles에 dev 입력`

---

### **🔹 5. 프론트엔드 (React) 설정**

1. **VSCode에서 프로젝트 열기**
    
    ```bash
    cd S12P11A305/Front/Andante-Front
    ```
    
2. **Node.js 버전 확인**
    
    ```bash
    node -v
    ```
    
    - 만약 버전이 없다면 [Node.js 설치](https://nodejs.org/ko/)
3. **패키지 설치**
    
    ```bash
    npm i
    ```
    
4. **환경변수 파일 생성 (`.env.development` & `.env.production`)**
    
    ```bash
    touch .env.development .env.production
    ```
    
    - `.env.development`
        
        ```
        VITE_KAKAO_CLIENT_ID=<카카오 API 클라이언트 ID>
        VITE_KAKAO_REDIRECT_URI=http://localhost:5173/auth/login/kakao
        VITE_NAVER_CLIENT_ID=<네이버 API 클라이언트 ID>
        VITE_NAVER_REDIRECT_URI=http://localhost:5173/auth/login/naver
        VITE_ORIGIN_URI=http://localhost:5173
        VITE_API_URI=http://localhost:8080
        VITE_S3_URI=https://andante.s3.ap-southeast-2.amazonaws.com
        ```
        
    - `.env.production`
        
        ```
        VITE_KAKAO_CLIENT_ID=<카카오 API 클라이언트 ID>
        VITE_KAKAO_REDIRECT_URI=https://www.adte.site/auth/login/kakao
        VITE_NAVER_CLIENT_ID=<네이버 API 클라이언트 ID>
        VITE_NAVER_REDIRECT_URI=https://www.adte.site/auth/login/naver
        VITE_ORIGIN_URI=https://www.adte.site
        VITE_API_URI=https://www.adte.site
        VITE_S3_URI=https://andante.s3.ap-southeast-2.amazonaws.com
        ```
        
5. **React 개발 환경 실행**
    
    ```bash
    npm run dev
    ```
    

---

### **🔹 6. 데이터베이스 설정 (MySQL)**

### **6.1 MySQL 설치**

- [공식 다운로드](https://dev.mysql.com/downloads/)
- 실행 확인:
    
    ```bash
    systemctl status mysql  # Linux (Ubuntu)
    sudo service mysql status  # macOS
    net start mysql  # Windows
    ```
    

### **6.2 `andante` 데이터베이스 생성**

```sql
CREATE DATABASE andante CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### **6.3 덤프파일 복원**

```bash
mysql -u root -p andante < /path/to/Andante_Dump20250221.sql
```

*(덤프파일 경로는 실제 경로로 변경해야 함.)*

### **6.4 복원 확인**

```sql
USE andante;
SHOW TABLES;
```

### **6.5 MySQL 사용자 계정 생성 (필요 시)**

```sql
CREATE USER 'andante_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON andante.* TO 'andante_user'@'localhost';
FLUSH PRIVILEGES;
```

---

### **🔹 7. Python 프로젝트 설정**

1. **PyCharm에서 `S12P11A305/Python` 폴더 열기**
2. `.env` 파일 추가
    
    ```
    AWS_ACCESS_KEY=<AWS 액세스 키>
    AWS_SECRET_KEY=<AWS 시크릿 키>
    AWS_S3_BUCKET=<AWS S3 버킷 이름>

    SPRING_SERVER_RESULT_URL=http://localhost:8080/api/challenges/similarity-result

    STREAM_NAME=andante_stream  # Redis Stream의 스트림 이름
    CONSUMER_GROUP_NAME=andante_similarity_calculator  # Redis Stream의 컨슈머 그룹 이름
    ```
    

### **🔹 7. Python 프로젝트 설정**

1. **PyCharm에서 `S12P11A305/Python` 폴더 열기**
2. **Conda 환경 생성**
    - 터미널(또는 Anaconda Prompt)에서 다음 명령어 실행:
    
    ```bash
    conda create --name Andante python=3.11
    ```
    
    - 환경 생성 후 활성화:
    
    ```bash
    conda activate Andante
    ```
    
3. **필요한 패키지 설치**
    - `requirements.txt` 파일을 참고하여 패키지 설치:
    
    ```bash
    pip install -r requirements.txt
    ```
    
    - 설치 완료 후, 패키지가 정상적으로 설치되었는지 확인:
    
    ```bash
    pip list
    ```
    
4. **환경 변수 파일 추가 (`.env`)**
    - `.env` 파일을 `S12P11A305/Python/` 경로에 추가.
5. **PyCharm에서 Conda 환경 설정**
    - `File` → `Settings` → `Project: Andante` → `Python Interpreter`
    - `Add Interpreter` → `Conda Environment` → `Existing Environment`
    - `Interpreter` 경로를 `Andante` 환경의 Python 실행 파일로 지정 (`conda env list` 명령어로 경로 확인 가능).
6. **서버 실행 확인**
    - Python 프로젝트에서 필요한 실행 명령어(`main.py` 또는 `app.py` 실행)를 확인한 후 실행:
    
    ```bash
    python main.py
    ```
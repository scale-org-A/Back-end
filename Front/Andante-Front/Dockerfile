FROM nginx:latest

# SSL 인증서 디렉토리 생성
RUN mkdir -p /etc/letsencrypt

# 빌드된 파일들 복사 (상대 경로로 수정)
COPY . /usr/share/nginx/html/

# assets 디렉토리 생성 및 권한 설정
RUN mkdir -p /usr/share/nginx/html/assets && \
    chmod -R 755 /usr/share/nginx/html

EXPOSE 80 443
CMD ["nginx", "-g", "daemon off;"]
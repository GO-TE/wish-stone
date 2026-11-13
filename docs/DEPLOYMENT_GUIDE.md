# Wish Stone (위시 스톤) 배포 가이드

> 최종 갱신: 2026-11-13 (v2.4 Production Baseline)

본 문서는 **Frontend (Vercel)** 및 **Backend (AWS Lightsail)** 1차 상용/테스트 배포 절차를 안내합니다.

---

## 1. Frontend (Expo Web) -> Vercel 배포

### 1.1 로컬 빌드 사전 검증 (완료됨)
```bash
# dist/ 정적 웹 번들 빌드
npm run build:web
```

### 1.2 Vercel CLI 배포 방법
1. Vercel CLI 설치 및 로그인:
   ```bash
   npm i -g vercel
   vercel login
   ```
2. 프로젝트 루트(`위시 스톤/`)에서 배포 실행:
   ```bash
   # 프리뷰 배포
   vercel
   
   # 프로덕션 배포
   vercel --prod
   ```
3. Vercel 대시보드 환경변수 설정:
   * Key: `EXPO_PUBLIC_API_URL`
   * Value: `https://api.yourdomain.com` (또는 Lightsail 서버 주소 `http://<Lightsail-IP>:8080`)

> `vercel.json`에 SPA 라우팅 리라이트(`/index.html`) 및 보안 헤더가 이미 설정되어 있습니다.

---

## 2. Backend (Spring Boot MSA) -> AWS Lightsail 배포

### 2.1 Lightsail 인스턴스 사양 추천
* **OS**: Ubuntu 22.04 LTS / 24.04 LTS
* **스펙**: 4GB RAM (월 $24) 또는 8GB RAM (월 $44)
  * Java 21 JRE 컨테이너 5개(각 -Xmx256m) + MySQL + Redis + Kafka 구동 시 약 2.2GB~2.8GB 메모리 소요

### 2.2 인스턴스 초기 환경 설정
```bash
# Docker 및 Docker Compose 플러그인 설치
sudo apt update && sudo apt install -y docker.io docker-compose-v2
sudo usermod -aG docker $USER
newgrp docker
```

### 2.3 프로덕션 컨테이너 일괄 기동
저장소의 `backend/` 디렉터리 내에서:
```bash
# 프로덕션 컴포즈 실행 (MySQL, Redis, Kafka, 5개 마이크로서비스)
docker compose -f docker-compose.prod.yml up -d --build

# 서비스 기동 상태 및 로그 확인
docker compose -f docker-compose.prod.yml ps
docker compose -f docker-compose.prod.yml logs -f gateway
```

### 2.4 Lightsail 방화벽 포트 허용
* Lightsail 콘솔 -> 네트워킹 -> IPv4 방화벽 규칙:
  * **80** (HTTP)
  * **443** (HTTPS)
  * **8080** (Gateway REST API - Nginx 연동 시 80/443 프록시 권장)

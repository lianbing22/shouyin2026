#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if ! command -v docker >/dev/null 2>&1; then
  echo "Docker 未安装或不在 PATH 中。请先启动 Docker Desktop。"
  exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "docker compose 不可用。请升级 Docker Desktop 或安装 Compose 插件。"
  exit 1
fi

if ! docker info >/dev/null 2>&1; then
  echo "Docker daemon 未运行。请先启动 Docker Desktop 或 OrbStack，然后重新执行 ./scripts/start.sh。"
  exit 1
fi

if [ ! -f .env ]; then
  cp .env.example .env
  echo "已创建 .env，你之后可以在里面补真实微信支付、DaxPay、云打印配置。"
fi

echo "构建 fuint 后端 jar..."
(cd fuintCatering/fuintBackend && mvn -q -DskipTests package)

echo "启动数据库、Redis、后端和前端..."
docker compose up -d --build mysql redis fuint-backend fuint-frontend

echo "等待后端服务..."
for i in $(seq 1 90); do
  if curl -fsS "http://localhost:8080/api/table/resolve?qrToken=demo-token" >/tmp/fuint-backend.json 2>/dev/null; then
    echo "后端已启动: http://localhost:8080"
    break
  fi
  if [ "$i" -eq 90 ]; then
    echo "后端未在预期时间内通过健康检查，最近日志如下："
    docker compose logs --tail=120 fuint-backend
    exit 1
  fi
  sleep 2
done

echo "等待前端入口..."
for i in $(seq 1 30); do
  if curl -fsS http://localhost:3000 >/dev/null 2>&1; then
    echo "前端已启动: http://localhost:3000"
    break
  fi
  if [ "$i" -eq 30 ]; then
    echo "前端未在预期时间内启动，最近日志如下："
    docker compose logs --tail=80 fuint-frontend
    exit 1
  fi
  sleep 1
done

cat <<'INFO'

启动完成：
  前端入口:     http://localhost:3000
  后端服务:     http://localhost:8080
  Swagger:      http://localhost:8080/swagger-ui.html

常用命令：
  查看日志: docker compose logs -f fuint-backend fuint-frontend
  停止服务: docker compose down

INFO

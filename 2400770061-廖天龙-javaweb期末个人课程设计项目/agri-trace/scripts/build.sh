#!/usr/bin/env bash
# ============================================================
# 本地一键构建：后端 jar + 前端 dist
# 用法：bash scripts/build.sh
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "==> [1/2] 构建后端 trace-server"
if command -v mvn >/dev/null 2>&1; then
  (cd trace-server && mvn -B clean package -DskipTests)
elif [ -x "./mvnw" ]; then
  (cd trace-server && ../mvnw -B clean package -DskipTests)
else
  echo "未找到 mvn，请先安装 Maven 3.9+ 或使用 Docker 构建："
  echo "  docker build -f deploy/docker/Dockerfile.server -t agritrace/server:1.0.0 ."
  exit 1
fi

echo "==> [2/2] 构建前端 trace-web"
(cd trace-web && npm install --no-audit --no-fund && npm run build)

echo ""
echo "构建完成："
echo "  后端 jar : trace-server/target/app.jar"
echo "  前端静态 : trace-web/dist/"

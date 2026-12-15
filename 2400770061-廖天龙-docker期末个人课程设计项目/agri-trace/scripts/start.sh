#!/usr/bin/env bash
# ============================================================
# 开机一键启动：Docker Desktop → 四容器 → 健康检查 → 打开浏览器
#
# 用法：
#   bash scripts/start.sh          # 启动并自动打开 http://localhost
#   NO_OPEN=1 bash scripts/start.sh # 只启动，不打开浏览器
#
# 说明：容器重启策略为 unless-stopped，Docker Desktop 起来后容器通常会自动恢复，
#       本脚本只是帮你等它就绪并兜底执行一次 compose up -d，可重复执行。
# ============================================================
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
COMPOSE_DIR="$ROOT_DIR/deploy/docker"
WAIT_DAEMON=240     # 等待 Docker 守护进程就绪的最长秒数
WAIT_HEALTH=240     # 等待四个容器 healthy 的最长秒数

info() { printf '\033[32m==>\033[0m %s\n' "$*"; }
warn() { printf '\033[33m[!]\033[0m %s\n' "$*"; }
fail() { printf '\033[31m[x]\033[0m %s\n' "$*"; }

# ------------------------------------------------------------
# 1. 确认 Docker 守护进程
# ------------------------------------------------------------
if docker info >/dev/null 2>&1; then
  info "Docker 已在运行"
else
  warn "Docker 未运行，尝试启动 Docker Desktop ..."

  DESKTOP_EXE=""
  for candidate in \
      "${LOCALAPPDATA:-$HOME/AppData/Local}/Programs/DockerDesktop/Docker Desktop.exe" \
      "/c/Program Files/Docker/Docker/Docker Desktop.exe" \
      "/c/Program Files/Docker/Docker/DockerDesktop.exe"; do
    if [ -f "$candidate" ]; then
      DESKTOP_EXE="$candidate"
      break
    fi
  done

  if [ -z "$DESKTOP_EXE" ]; then
    fail "没找到 Docker Desktop.exe，请手动启动 Docker Desktop 后重新运行本脚本"
    exit 1
  fi

  # Windows 路径需要反斜杠形式交给 cmd start
  WIN_PATH="$(cygpath -w "$DESKTOP_EXE" 2>/dev/null || echo "$DESKTOP_EXE")"
  cmd //c start "" "$WIN_PATH" >/dev/null 2>&1

  printf '    等待 Docker 引擎就绪'
  ready=0
  for _ in $(seq 1 $((WAIT_DAEMON / 3))); do
    if docker info >/dev/null 2>&1; then ready=1; break; fi
    printf '.'
    sleep 3
  done
  echo
  if [ "$ready" -ne 1 ]; then
    fail "等待超时（${WAIT_DAEMON}s）。请确认 Docker Desktop 已启动并显示 Engine running，再重试"
    exit 1
  fi
  info "Docker 引擎已就绪"
fi

# ------------------------------------------------------------
# 2. 准备 .env 并启动容器
# ------------------------------------------------------------
cd "$COMPOSE_DIR" || { fail "找不到 $COMPOSE_DIR"; exit 1; }

if [ ! -f .env ]; then
  info "未找到 .env，从 .env.example 复制"
  cp .env.example .env
fi

# 读取端口配置（默认与 compose 保持一致）
WEB_PORT="$(sed -n 's/^WEB_PORT=//p' .env | tail -1)"; WEB_PORT="${WEB_PORT:-80}"
APP_PORT="$(sed -n 's/^APP_PORT=//p' .env | tail -1)"; APP_PORT="${APP_PORT:-18080}"

info "启动容器（app / mysql / redis / nginx）"
if ! docker compose up -d; then
  fail "docker compose up 失败，请查看：cd deploy/docker && docker compose logs"
  exit 1
fi

# ------------------------------------------------------------
# 3. 等待健康检查
# ------------------------------------------------------------
printf '    等待服务健康检查'
healthy=0
for _ in $(seq 1 $((WAIT_HEALTH / 5))); do
  total=0
  ok=0
  for c in agri-mysql agri-redis agri-app agri-nginx; do
    total=$((total + 1))
    status="$(docker inspect --format '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$c" 2>/dev/null || echo missing)"
    [ "$status" = "healthy" ] && ok=$((ok + 1))
  done
  if [ "$ok" -eq "$total" ]; then healthy=1; break; fi
  printf '.'
  sleep 5
done
echo

if [ "$healthy" -ne 1 ]; then
  fail "部分容器未就绪，当前状态："
  docker compose ps
  echo
  warn "排查：docker compose logs --tail=50 app"
  exit 1
fi

# 再确认一次 Web 端口真的能响应
code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "http://localhost:${WEB_PORT}/healthz" 2>/dev/null || echo 000)"
if [ "$code" != "200" ]; then
  warn "容器已 healthy，但 http://localhost:${WEB_PORT} 返回 ${code}，请检查端口是否被占用"
fi

# ------------------------------------------------------------
# 4. 输出入口信息
# ------------------------------------------------------------
echo
docker compose ps --format "table {{.Name}}\t{{.Status}}\t{{.Ports}}"
echo
info "启动完成，访问地址："
echo "    网页      http://localhost${WEB_PORT:+:$WEB_PORT}" | sed 's|:80$||'
echo "    接口文档  http://localhost:${WEB_PORT}/doc.html"
echo "    后端直连  http://localhost:${APP_PORT}/api"
echo
echo "    演示账号  admin / ent_qiandao / reg_gov / farmer_xiuwen"
echo "    统一密码  123456"
echo "    示例溯源码 GZ202609180001231（全链路）、GZ202610080000344（已召回）"
echo

if [ "${NO_OPEN:-0}" != "1" ]; then
  info "正在打开浏览器 ..."
  cmd //c start "" "http://localhost:${WEB_PORT}" >/dev/null 2>&1 || true
fi

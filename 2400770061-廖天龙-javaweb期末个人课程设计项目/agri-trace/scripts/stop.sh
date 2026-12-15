#!/usr/bin/env bash
# ============================================================
# 停止服务
#   bash scripts/stop.sh       # 停止并移除容器（保留数据卷，下次启动数据还在）
#   bash scripts/stop.sh -v    # 连同数据卷一起删除（下次启动会重新初始化数据库）
# ============================================================
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR/deploy/docker" || exit 1

if [ "${1:-}" = "-v" ]; then
  echo "==> 停止容器并删除数据卷（数据库将被清空）"
  docker compose down -v
else
  echo "==> 停止容器（数据卷保留）"
  docker compose down
fi

docker compose ps

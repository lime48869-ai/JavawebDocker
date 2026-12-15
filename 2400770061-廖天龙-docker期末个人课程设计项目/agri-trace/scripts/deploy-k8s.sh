#!/usr/bin/env bash
# ============================================================
# Kubernetes 部署（minikube / kind / 任意集群）
# 前置：已构建并推送镜像 agritrace/server:1.0.0、agritrace/web:1.0.0
# 用法：bash scripts/deploy-k8s.sh
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
K8S_DIR="$ROOT_DIR/deploy/k8s"

echo "==> [1/5] 创建命名空间与配置"
kubectl apply -f "$K8S_DIR/00-namespace.yaml"
kubectl apply -f "$K8S_DIR/01-config.yaml"

echo "==> [2/5] 用 sql 目录生成初始化脚本 ConfigMap"
kubectl -n agri-trace create configmap agri-sql \
  --from-file="$ROOT_DIR/sql/01-schema.sql" \
  --from-file="$ROOT_DIR/sql/02-data.sql" \
  --dry-run=client -o yaml | kubectl apply -f -

echo "==> [3/5] 部署 MySQL / Redis"
kubectl apply -f "$K8S_DIR/02-mysql.yaml"
kubectl apply -f "$K8S_DIR/03-redis.yaml"

echo "==> [4/5] 部署后端与前端"
kubectl apply -f "$K8S_DIR/04-app.yaml"
kubectl apply -f "$K8S_DIR/05-web.yaml"

echo "==> [5/5] 配置 Ingress"
kubectl apply -f "$K8S_DIR/06-ingress.yaml"

echo ""
kubectl -n agri-trace get pods,svc,ingress
echo ""
echo "提示：本地测试可执行"
echo "  echo \"127.0.0.1 agri-trace.local\" | sudo tee -a /etc/hosts"
echo "  minikube tunnel   # 或 kubectl port-forward -n agri-trace svc/web 8080:80"

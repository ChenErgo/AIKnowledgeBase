#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "$0")" && pwd)
if [[ -f "$ROOT_DIR/.env" ]]; then
  set -a
  # shellcheck source=/dev/null
  source "$ROOT_DIR/.env"
  set +a
fi

API_BASE=${API_BASE:-http://localhost:8080}
USERNAME=${DEMO_HR_USERNAME:-hr_user}
PASSWORD=${DEMO_HR_PASSWORD:-123456}

login_payload=$(printf '{"username":"%s","password":"%s"}' "$USERNAME" "$PASSWORD")
login_response=$(curl -s -X POST "$API_BASE/api/auth/login" \
  -H 'Content-Type: application/json' \
  -d "$login_payload")

compact_login=$(printf '%s' "$login_response" | tr -d '\n')
access_token=$(printf '%s' "$compact_login" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')

if [[ -z "$access_token" ]]; then
  echo "Login failed or accessToken missing. Response:"
  echo "$login_response"
  exit 1
fi

echo "Login OK. Token acquired."

chat_payload='{"question":"请问年假政策如何规定？"}'
chat_response=$(curl -s -X POST "$API_BASE/api/chat" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $access_token" \
  -d "$chat_payload")

echo "\n/api/chat response:"
echo "$chat_response"

ticket_payload='{"subject":"Payroll access issue","content":"员工无法登录薪资系统，提示权限不足。需要尽快恢复访问。"}'
ticket_response=$(curl -s -X POST "$API_BASE/api/ticket/draft" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $access_token" \
  -d "$ticket_payload")

echo "\n/api/ticket/draft response:"
echo "$ticket_response"

metrics_response=$(curl -s -X GET "$API_BASE/api/metrics" \
  -H "Authorization: Bearer $access_token")

echo "\n/api/metrics response:"
echo "$metrics_response"

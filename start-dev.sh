#!/usr/bin/env bash
# 백엔드와 프론트엔드 개발 서버를 백그라운드로 켠다. 터미널을 닫아도 계속 실행된다. 끌 때는 stop-dev.sh를 쓴다.
# Mac 기본 bash(3.2)에서 실행되도록 그 버전에 있는 문법만 쓴다.

ROOT="$(cd "$(dirname "$0")" && pwd -P)"
BACKEND_LOG=/tmp/lottomate-backend.log
FRONTEND_LOG=/tmp/lottomate-frontend.log
BACKEND_PID=""
FRONTEND_PID=""

# 포트에 연결되면 성공. curl의 7은 연결할 수 없다는 뜻이다.
listening() {
  curl -s -o /dev/null --max-time 2 "http://localhost:$1"
  [ $? -ne 7 ]
}

# 이름, 주소, 프로세스 번호, 로그. 응답이 올 때까지 기다리고, 도중에 꺼지면 로그를 보여준다.
wait_ready() {
  local end=$((SECONDS + 120))
  while [ "$SECONDS" -lt "$end" ]; do
    if curl -sf -o /dev/null --max-time 2 "$2"; then
      echo "$1: 준비됨"
      return 0
    fi
    if [ -n "$3" ] && ! kill -0 "$3" 2>/dev/null; then
      echo "$1: 켜지 못했습니다. 로그의 마지막 부분입니다. ($4)"
      tail -n 20 "$4"
      return 1
    fi
    sleep 1
  done
  echo "$1: 아직 준비되지 않았습니다. 로그를 확인하세요. ($4)"
  return 1
}

if [ ! -f "$ROOT/backend/.env" ]; then
  echo "[안내] backend/.env가 없어 시험용 Docker DB에 접속합니다."
  echo "       DB가 꺼져 있으면 먼저 docker compose up -d --wait 를 실행하세요."
  echo
fi

if listening 8080; then
  echo "백엔드: 8080 포트를 이미 쓰고 있어 새로 켜지 않습니다."
else
  echo "백엔드: 켜는 중"
  (cd "$ROOT/backend" && exec nohup ./gradlew bootRun --console=plain) >"$BACKEND_LOG" 2>&1 </dev/null &
  BACKEND_PID=$!
fi

if listening 5173; then
  echo "프론트엔드: 5173 포트를 이미 쓰고 있어 새로 켜지 않습니다."
else
  if [ ! -d "$ROOT/frontend/node_modules" ]; then
    echo "프론트엔드: 라이브러리를 설치하는 중"
    (cd "$ROOT/frontend" && npm install) || exit 1
  fi
  echo "프론트엔드: 켜는 중"
  (cd "$ROOT/frontend" && exec nohup npm run dev) >"$FRONTEND_LOG" 2>&1 </dev/null &
  FRONTEND_PID=$!
fi

echo
echo "준비될 때까지 기다립니다. 보통 1분 안에 끝납니다."
FAILED=0
wait_ready "백엔드" http://localhost:8080/actuator/health "$BACKEND_PID" "$BACKEND_LOG" || FAILED=1
wait_ready "프론트엔드" http://localhost:5173 "$FRONTEND_PID" "$FRONTEND_LOG" || FAILED=1
echo
echo "화면             http://localhost:5173"
echo "API 문서         http://localhost:8080/swagger-ui.html"
echo "백엔드 로그      $BACKEND_LOG"
echo "프론트엔드 로그  $FRONTEND_LOG"
exit "$FAILED"

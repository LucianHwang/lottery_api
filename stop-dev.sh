#!/usr/bin/env bash
# 이 폴더에서 켠 백엔드와 프론트엔드 개발 서버를 끈다.
# 포트가 아니라 실행 경로로 찾으므로 같은 포트를 쓰는 다른 프로그램은 끄지 않는다.

ROOT="$(cd "$(dirname "$0")" && pwd -P)"

# 실행 명령에 두 글자가 모두 들어 있는 프로세스 번호
find_pids() {
  ps axww -o pid= -o command= |
    FIND_PATH="$1" FIND_TEXT="$2" awk 'index($0, ENVIRON["FIND_PATH"]) && index($0, ENVIRON["FIND_TEXT"]) { print $1 }'
}

# 이름, 프로세스 번호들. 10초 안에 스스로 꺼지지 않으면 강제로 끈다.
stop() {
  local name="$1" pid tries=0
  shift
  if [ $# -eq 0 ]; then
    echo "$name: 켜져 있지 않습니다."
    return
  fi
  kill "$@" 2>/dev/null
  for pid in "$@"; do
    while kill -0 "$pid" 2>/dev/null; do
      if [ "$tries" -ge 10 ]; then
        kill -9 "$pid" 2>/dev/null
        break
      fi
      tries=$((tries + 1))
      sleep 1
    done
  done
  echo "$name: 껐습니다."
}

# 프로세스 번호가 여러 개일 수 있어 따옴표로 묶지 않는다. Gradle은 서버와 별도 프로세스라 함께 끈다.
stop "백엔드" \
  $(find_pids "$ROOT/backend/build/classes" "com.lottomate.LottomateApplication") \
  $(find_pids "$ROOT/backend/gradle/wrapper/gradle-wrapper.jar" "bootRun")
stop "프론트엔드" $(find_pids "$ROOT/frontend/node_modules/.bin/vite" "vite")

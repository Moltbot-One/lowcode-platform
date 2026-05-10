#!/bin/bash

ELCP_HOME="$(cd "$(dirname "$0")/.." && pwd)"

echo "============================================"
echo "  智建云擎 (ELCP) - 企业级低代码平台"
echo "  Enterprise Low-Code Application Platform"
echo "============================================"
echo ""

# Build classpath for backend
build_classpath() {
    local CP="$ELCP_HOME/server/target/classes"
    for jar in $(find ~/.m2/repository -name "*.jar" ! -name "*-sources*" ! -name "*-javadoc*" ! -name "*-tests*" 2>/dev/null | sort); do
        CP="$CP:$jar"
    done
    
    # Remove old slf4j-api 1.7.x
    local CLEAN_CP=""
    local IFS_OLD="$IFS"
    IFS=':'
    local PARTS=($CP)
    IFS="$IFS_OLD"
    for part in "${PARTS[@]}"; do
        if echo "$part" | grep -q "slf4j-api/1\."; then
            continue
        fi
        if [ -n "$CLEAN_CP" ]; then
            CLEAN_CP="$CLEAN_CP:$part"
        else
            CLEAN_CP="$part"
        fi
    done
    echo "$CLEAN_CP"
}

start_backend() {
    echo "[1/2] Starting backend server..."
    
    if pgrep -f "com.elcp.ElcpApplication" > /dev/null 2>&1; then
        echo "  Backend is already running."
        return 0
    fi
    
    cd "$ELCP_HOME/server"
    
    if [ ! -d "target/classes" ]; then
        echo "  Compiling backend..."
        mvn compile -o -q
    fi
    
    local CP=$(build_classpath)
    nohup java -cp "$CP" com.elcp.ElcpApplication > "$ELCP_HOME/logs/backend.log" 2>&1 &
    local PID=$!
    echo "  Backend PID: $PID"
    
    for i in $(seq 1 30); do
        sleep 2
        if grep -q "Started ElcpApplication" "$ELCP_HOME/logs/backend.log" 2>/dev/null; then
            echo "  Backend started successfully on port 8081"
            return 0
        fi
        if grep -q "APPLICATION FAILED" "$ELCP_HOME/logs/backend.log" 2>/dev/null; then
            echo "  Backend failed to start. Check logs/backend.log"
            return 1
        fi
    done
    echo "  Backend startup timeout. Check logs/backend.log"
    return 1
}

start_frontend() {
    echo "[2/2] Starting frontend dev server..."
    
    if curl -s http://localhost:5173 > /dev/null 2>&1; then
        echo "  Frontend is already running."
        return 0
    fi
    
    cd "$ELCP_HOME/ui"
    nohup npm run dev -- --host 0.0.0.0 --port 5173 > "$ELCP_HOME/logs/frontend.log" 2>&1 &
    local PID=$!
    echo "  Frontend PID: $PID"
    
    sleep 5
    if curl -s http://localhost:5173 > /dev/null 2>&1; then
        echo "  Frontend started successfully on port 5173"
        return 0
    else
        echo "  Frontend may still be starting. Check logs/frontend.log"
        return 1
    fi
}

mkdir -p "$ELCP_HOME/logs"

start_backend
start_frontend

echo ""
echo "============================================"
echo "  Platform is ready!"
echo "  Frontend: http://localhost:5173"
echo "  Backend:  http://localhost:8081"
echo "  API Docs: http://localhost:8081/doc/swagger-ui.html"
echo "  H2 Console: http://localhost:8081/h2-console"
echo ""
echo "  Default login: admin / Admin@123456"
echo "============================================"

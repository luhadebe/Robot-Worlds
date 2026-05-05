#!/bin/bash

PORTS=(5000 5001 5002)

for PORT in "${PORTS[@]}"; do
  PID=$(lsof -t -i :$PORT)

  if [ -n "$PID" ]; then
    echo "Killing process on port $PORT (PID: $PID)"
    kill -9 $PID
  else
    echo "No process running on port $PORT"
  fi
done

#!/usr/bin/env bash

BASE="${BASE:-http://localhost:8080}"
JSON='Content-Type: application/json'
DOCTOR_ID="${DOCTOR_ID:-1}"

EXISTING=$(curl -s "$BASE/visits?doctorId=$DOCTOR_ID")
START=""
END=""
for d in $(seq -w 1 30); do
  CANDIDATE="2031-04-${d}T10:00:00"
  if ! echo "$EXISTING" | grep -q "$CANDIDATE"; then
    START="$CANDIDATE"
    END="2031-04-${d}T10:30:00"
    break
  fi
done

if [ -z "$START" ]; then
  echo "No free days in april 2031 for doctor with id=$DOCTOR_ID"
  exit 1
fi

echo "test slot: doctorId=$DOCTOR_ID, $START - $END"
for i in $(seq 1 20); do
  curl -s -o /dev/null -w '%{http_code}\n' -X POST "$BASE/visits" \
    -H "$JSON" \
    -d "{\"doctorId\": $DOCTOR_ID, \"startTime\": \"$START\", \"endTime\": \"$END\"}" &
done | sort | uniq -c
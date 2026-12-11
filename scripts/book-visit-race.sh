#!/usr/bin/env bash

BASE="${BASE:-http://localhost:8080}"
JSON='Content-Type: application/json'
DOCTOR_ID="${DOCTOR_ID:-1}"
PATIENT1_ID="${PATIENT1_ID:-1}"
PATIENT2_ID="${PATIENT2_ID:-2}"

VISIT_ID=""
for d in $(seq -w 1 31); do
  START="2031-03-${d}T09:00:00"
  END="2031-03-${d}T09:30:00"
  RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE/visits" -H "$JSON" \
    -d "{\"doctorId\": $DOCTOR_ID, \"startTime\": \"$START\", \"endTime\": \"$END\"}")
  CODE=$(echo "$RESPONSE" | tail -n1)
  if [ "$CODE" = "201" ]; then
    VISIT_ID=$(echo "$RESPONSE" | head -n1 | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
    echo "Visit created. Visit id=$VISIT_ID ($START - $END)"
    break
  fi
done

if [ -z "$VISIT_ID" ]; then
  echo "Cannot create a visit in march 2031 (check if the doctor of id =$DOCTOR_ID exists)"
  exit 1
fi

for i in $(seq 1 10); do
  if [ $((i % 2)) -eq 0 ]; then
    PID=$PATIENT2_ID
  else
    PID=$PATIENT1_ID
  fi
  curl -s -o /dev/null -w '%{http_code}\n' -X PATCH "$BASE/visits/$VISIT_ID/book" \
    -H "$JSON" -d "{\"patientId\": $PID}" &
done | sort | uniq -c
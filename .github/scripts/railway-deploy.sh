#!/bin/sh
# Redeploy the GHCR image already configured on the Railway service, then
# refuse to go green until that deployment is SUCCESS and the public URL answers.
set -eu

service="$RAILWAY_SERVICE"
base="${PRODUCTION_URL%/}"

echo "Pulling the image configured on service ${service} and deploying it"
railway redeploy --from-source --service "$service" --yes --json

# Allow a little clock skew between this runner and Railway.
started=$(($(date -u +%s) - 30))
deadline=$(($(date -u +%s) + 360))

while :; do
  now=$(date -u +%s)
  if [ "$now" -gt "$deadline" ]; then
    echo "::error title=Railway deploy::No successful deployment appeared within 6 minutes"
    railway deployment list --service "$service" --limit 3 --json || true
    exit 1
  fi

  json=$(railway deployment list --service "$service" --limit 5 --json)
  status=$(printf '%s' "$json" | jq -r 'max_by(.createdAt) | .status // empty')
  created=$(printf '%s' "$json" | jq -r 'max_by(.createdAt) | .createdAt // empty')
  created_epoch=$(date -u -d "$created" +%s 2>/dev/null || echo 0)
  echo "Latest deployment: ${status:-unknown} at ${created:-unknown}"

  if [ "$created_epoch" -ge "$started" ]; then
    case "$status" in
      SUCCESS) break ;;
      FAILED|CRASHED)
        echo "::error title=Railway deploy::Deployment ${status}"
        printf '%s\n' "$json"
        exit 1
        ;;
    esac
  fi
  sleep 10
done

echo "Polling ${base}/actuator/health and ${base}/"
attempt=1
while [ "$attempt" -le 30 ]; do
  health_code=$(curl -sS -o /tmp/railway-health.json -w "%{http_code}" "${base}/actuator/health" || echo "000")
  home_code=$(curl -sS -o /dev/null -w "%{http_code}" "${base}/" || echo "000")
  if [ "$health_code" = "200" ] && [ "$home_code" = "200" ] && grep -q '"status":"UP"' /tmp/railway-health.json; then
    echo "Production is up: ${base}"
    if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
      echo "Production: ${base}" >> "$GITHUB_STEP_SUMMARY"
    fi
    exit 0
  fi
  echo "attempt ${attempt}: health=${health_code} home=${home_code}"
  attempt=$((attempt + 1))
  sleep 5
done

echo "::error title=Smoke test::${base} did not return health UP and a 200 home page"
exit 1

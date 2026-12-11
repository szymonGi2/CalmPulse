#!/usr/bin/env bash
# Status Line dla Claude Code: branch Git | model | kontekst / koszt sesji
# Claude Code przekazuje JSON na stdin.

export LC_ALL=C  # kropka dziesiętna niezależnie od locale (printf %f)

input=$(cat)

if ! command -v jq >/dev/null 2>&1; then
  echo "CalmPulse | brak jq (brew install jq)"
  exit 0
fi

model=$(printf '%s' "$input" | jq -r '.model.display_name // .model.id // "?"')
cwd=$(printf '%s' "$input" | jq -r '.workspace.current_dir // .cwd // "."')
cost=$(printf '%s' "$input" | jq -r '.cost.total_cost_usd // 0')

# Zużycie kontekstu: preferuj gotowy procent, w razie braku policz z tokenów.
ctx_pct=$(printf '%s' "$input" | jq -r '
  (.context_window.used_percentage
   // (if (.context_window.context_window_size // 0) > 0
       then ((.context_window.total_input_tokens // 0) * 100 / .context_window.context_window_size)
       else empty end)
   // 0) | floor')

branch=$(git -C "$cwd" branch --show-current 2>/dev/null)
[ -z "$branch" ] && branch="(brak gita)"

printf '⎇ %s | %s | ctx %s%% / $%.2f\n' "$branch" "$model" "$ctx_pct" "$cost"

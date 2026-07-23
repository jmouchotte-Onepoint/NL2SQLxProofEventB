#!/bin/bash
set -euo pipefail
IFS=$'\n\t'

echo ###### Start custom init script

kc.sh build --db=postgres
# To debug build add : --verbose
kc.sh show-config

if [[ -f /import/realm.json ]]; then
  echo "Importing realm from /import/realm.json"
  kc.sh import --file /import/realm.json
fi

echo ###### End custom init script

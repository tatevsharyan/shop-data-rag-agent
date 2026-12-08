#!/usr/bin/env bash
# Builds data/olist.db from the Olist CSVs.
# Put the Kaggle files in data/raw/ first (unzip archive.zip -d data/raw).
set -euo pipefail
cd "$(dirname "$0")/.."
rm -f data/olist.db
sqlite3 -bail data/olist.db < scripts/build_db.sql
echo "Built data/olist.db"

#!/bin/bash

# Configuration
URL="http://localhost:8080/api/orders"
RESET_URL="http://localhost:8080/api/products/reset"
STATS_URL="http://localhost:8080/api/orders/stats"

# Parameters
MODE=$1       # "pessimistic" or "optimistic"
REQUESTS=$2   # Number of requests to fire
QUANTITY=$3   # Quantity per request

if [[ -z "$MODE" || -z "$REQUESTS" || -z "$QUANTITY" ]]; then
  echo "Usage: ./concurrent-test.sh <mode> <requests> <quantity>"
  echo "Example: ./concurrent-test.sh optimistic 20 1"
  exit 1
fi

echo "--------------------------------------------------"
echo "RESETTING DATABASE..."
curl -s -X POST $RESET_URL > /dev/null
echo "Database reset to stock: 20"
echo "--------------------------------------------------"

echo "Starting $REQUESTS concurrent requests in '$MODE' mode..."
echo "--------------------------------------------------"

# Loop to fire requests in the background
for i in $(seq 1 $REQUESTS)
do
  # Fire request in background (&)
  curl -s -X POST -H "Content-Type: application/json" \
       -d "{\"productId\": 1, \"quantity\": $QUANTITY, \"userId\": $i}" \
       "$URL/$MODE" > /dev/null &
done

# Wait for all background processes to finish
wait

echo ""
echo "--------------------------------------------------"
echo "All requests finished. Fetching stats..."
echo "--------------------------------------------------"

# Fetch and display stats
curl -s $STATS_URL
echo ""
#!/bin/bash

# Test Supabase Auth API directly

SUPABASE_URL="https://coqnlmlstaegkxhbcjzo.supabase.co"
SUPABASE_KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvcW5sbWxzdGFlZ2t4aGJjanpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY2NzU4MzYsImV4cCI6MjA5MjI1MTgzNn0.yWw3WDEU1yPJNdzKBr23baGXOmdzA24JpYBBfLyEBKk"

echo "=== Testing Supabase Auth Signup API ==="
echo ""
echo "Test 1: Simple signup with basic email"
curl -X POST "$SUPABASE_URL/auth/v1/signup" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test1@example.com",
    "password":"Test@12345"
  }' | jq .

echo ""
echo "Test 2: Signup with different email"
curl -X POST "$SUPABASE_URL/auth/v1/signup" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test2@example.com",
    "password":"Password123"
  }' | jq .

echo ""
echo "Test 3: Check Auth settings"
curl -X GET "$SUPABASE_URL/auth/v1/settings" \
  -H "apikey: $SUPABASE_KEY" | jq .

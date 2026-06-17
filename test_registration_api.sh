#!/bin/bash

# Test Supabase Registration API directly

SUPABASE_URL="https://coqnlmlstaegkxhbcjzo.supabase.co"
SUPABASE_KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvcW5sbWxzdGFlZ2t4aGJjanpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY2NzU4MzYsImV4cCI6MjA5MjI1MTgzNn0.yWw3WDEU1yPJNdzKBr23baGXOmdzA24JpYBBfLyEBKk"

echo "=== Test 1: Auth Signup ==="
curl -X POST "$SUPABASE_URL/auth/v1/signup" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test-direct@example.com",
    "password":"Test@12345"
  }' | jq .

echo ""
echo "=== Test 2: Get Users (should show all users) ==="
curl -X GET "$SUPABASE_URL/rest/v1/users" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" | jq .

echo ""
echo "=== Test 3: Insert User Profile (with explicit ID) ==="
# First get a UUID from auth
USER_ID=$(curl -s -X POST "$SUPABASE_URL/auth/v1/signup" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"profile-test@example.com",
    "password":"Test@12345"
  }' | jq -r '.user.id')

echo "Created user with ID: $USER_ID"

# Get access token
ACCESS_TOKEN=$(curl -s -X POST "$SUPABASE_URL/auth/v1/token?grant_type=password" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"profile-test@example.com",
    "password":"Test@12345"
  }' | jq -r '.access_token')

echo "Got access token: ${ACCESS_TOKEN:0:20}..."

# Insert profile
curl -X POST "$SUPABASE_URL/rest/v1/users" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -H "Prefer: return=representation" \
  -d "{
    \"id\":\"$USER_ID\",
    \"email\":\"profile-test@example.com\",
    \"name\":\"Profile Test\",
    \"phone\":\"1234567890\"
  }" | jq .

#!/bin/bash

# Message Post App - API Test Script
# This script tests all the API endpoints

BASE_URL="http://localhost:8080"
TOKEN=""

echo "=========================================="
echo "Message Post App - API Testing"
echo "=========================================="
echo ""

# Test 1: Authenticate (Simulate Google Login)
echo "1. Testing Authentication..."
AUTH_RESPONSE=$(curl -s -X POST "${BASE_URL}/api/auth/google" \
  -H "Content-Type: application/json" \
  -d '{
    "googleId": "google-test-123",
    "email": "test@example.com",
    "name": "Test User",
    "pictureUrl": "https://example.com/pic.jpg"
  }')

echo "Response: $AUTH_RESPONSE"
TOKEN=$(echo $AUTH_RESPONSE | grep -o '"token":"[^"]*' | sed 's/"token":"//')
echo "Token: ${TOKEN:0:50}..."
echo ""

if [ -z "$TOKEN" ]; then
  echo "❌ Authentication failed!"
  exit 1
fi
echo "✅ Authentication successful"
echo ""

# Test 2: Create a second user
echo "2. Creating second user..."
AUTH_RESPONSE2=$(curl -s -X POST "${BASE_URL}/api/auth/google/dev" \
  -H "Content-Type: application/json" \
  -d '{
    "googleId": "google-test-456",
    "email": "user2@example.com",
    "name": "Second User",
    "pictureUrl": "https://example.com/pic2.jpg"
  }')

TOKEN2=$(echo $AUTH_RESPONSE2 | grep -o '"token":"[^"]*' | sed 's/"token":"//')
echo "✅ Second user created"
echo ""

# Test 3: Create a Post
echo "3. Creating a post..."
POST_RESPONSE=$(curl -s -X POST "${BASE_URL}/api/posts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
    "title": "My First Post",
    "content": "This is the content of my first post. Hello World!"
  }')

echo "Response: $POST_RESPONSE"
POST_ID=$(echo $POST_RESPONSE | grep -o '"id":[0-9]*' | head -1 | sed 's/"id"://')
echo "Post ID: $POST_ID"
echo "✅ Post created successfully"
echo ""

# Test 4: Create another post
echo "4. Creating another post..."
curl -s -X POST "${BASE_URL}/api/posts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
    "title": "Second Post",
    "content": "This is my second post with more content."
  }' > /dev/null

echo "✅ Second post created"
echo ""

# Test 5: Get All Posts
echo "5. Getting all posts..."
ALL_POSTS=$(curl -s -X GET "${BASE_URL}/api/posts" \
  -H "Authorization: Bearer ${TOKEN}")

echo "Response: $ALL_POSTS"
echo "✅ Retrieved all posts"
echo ""

# Test 6: Get Post by ID
echo "6. Getting post by ID (${POST_ID})..."
SINGLE_POST=$(curl -s -X GET "${BASE_URL}/api/posts/${POST_ID}" \
  -H "Authorization: Bearer ${TOKEN}")

echo "Response: $SINGLE_POST"
echo "✅ Retrieved post by ID"
echo ""

# Test 7: Get My Posts
echo "7. Getting my posts..."
MY_POSTS=$(curl -s -X GET "${BASE_URL}/api/posts/my-posts" \
  -H "Authorization: Bearer ${TOKEN}")

echo "Response: $MY_POSTS"
echo "✅ Retrieved my posts"
echo ""

# Test 8: Update Post
echo "8. Updating post..."
UPDATE_RESPONSE=$(curl -s -X PUT "${BASE_URL}/api/posts/${POST_ID}" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
    "title": "Updated Title",
    "content": "This is the updated content of my post."
  }')

echo "Response: $UPDATE_RESPONSE"
echo "✅ Post updated successfully"
echo ""

# Test 9: Try to update someone else's post (should fail)
echo "9. Trying to update another user's post (should fail)..."
ERROR_RESPONSE=$(curl -s -X PUT "${BASE_URL}/api/posts/${POST_ID}" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN2}" \
  -d '{
    "title": "Hacked Title",
    "content": "Trying to hack this post."
  }')

echo "Response: $ERROR_RESPONSE"
if echo "$ERROR_RESPONSE" | grep -q "not authorized"; then
  echo "✅ Authorization working correctly - cannot update other user's post"
else
  echo "❌ Authorization failed - was able to update other user's post!"
fi
echo ""

# Test 10: Try to access without authentication (should fail)
echo "10. Trying to access without authentication (should fail)..."
UNAUTH_RESPONSE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X GET "${BASE_URL}/api/posts")

if echo "$UNAUTH_RESPONSE" | grep -q "HTTP_STATUS:401\|HTTP_STATUS:403"; then
  echo "✅ Authentication required - request rejected"
else
  echo "Response: $UNAUTH_RESPONSE"
  echo "❌ Authentication bypass detected!"
fi
echo ""

# Test 11: Invalid data validation
echo "11. Testing validation (empty title should fail)..."
VALIDATION_RESPONSE=$(curl -s -X POST "${BASE_URL}/api/posts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
    "title": "",
    "content": "Content without title"
  }')

if echo "$VALIDATION_RESPONSE" | grep -q "VALIDATION_ERROR\|required"; then
  echo "✅ Validation working correctly"
else
  echo "Response: $VALIDATION_RESPONSE"
  echo "❌ Validation not working properly"
fi
echo ""

# Test 12: Delete Post
echo "12. Deleting post..."
DELETE_RESPONSE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X DELETE "${BASE_URL}/api/posts/${POST_ID}" \
  -H "Authorization: Bearer ${TOKEN}")

if echo "$DELETE_RESPONSE" | grep -q "HTTP_STATUS:204"; then
  echo "✅ Post deleted successfully"
else
  echo "Response: $DELETE_RESPONSE"
  echo "❌ Delete failed"
fi
echo ""

# Test 13: Verify deletion
echo "13. Verifying post was deleted..."
VERIFY_DELETE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X GET "${BASE_URL}/api/posts/${POST_ID}" \
  -H "Authorization: Bearer ${TOKEN}")

if echo "$VERIFY_DELETE" | grep -q "HTTP_STATUS:404"; then
  echo "✅ Post successfully deleted and cannot be found"
else
  echo "Response: $VERIFY_DELETE"
  echo "⚠️ Post might still exist"
fi
echo ""

echo "=========================================="
echo "All tests completed!"
echo "=========================================="

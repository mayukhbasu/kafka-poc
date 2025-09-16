#!/bin/bash
BASE_URL="http://localhost:8082/api"

echo "================= STEP 1: Create Order ================="
ORDER_RESPONSE=$(curl -s -X POST "$BASE_URL/orders" \
     -H "Content-Type: application/json" \
     -d '{
           "bookId": "B1",
           "authorId": "A1",
           "region": "UK",
           "quantity": 2,
           "unitPrice": 12.99,
           "totalPrice": 25.98,
           "paymentStatus": "PAID",
           "orderStatus": "PLACED"
         }')

echo "Order Response: $ORDER_RESPONSE"

# extract generated orderId using jq (ensure jq installed)
ORDER_ID=$(echo $ORDER_RESPONSE | jq -r '.orderId')

echo "Generated OrderId: $ORDER_ID"

echo "================= STEP 2: Update Order Status ================="
curl -s -X PATCH "$BASE_URL/orders/$ORDER_ID/status?status=COMPLETED" \
     -H "Content-Type: application/json"

echo ""
echo "================= STEP 3: Increase Inventory ================="
curl -s -X POST "$BASE_URL/inventory/B1/UK/increase?qty=10" \
     -H "Content-Type: application/json"

echo ""
echo "================= STEP 4: Decrease Inventory ================="
curl -s -X POST "$BASE_URL/inventory/B1/UK/decrease?qty=2" \
     -H "Content-Type: application/json"

echo ""
echo "================= STEP 5: Create Royalty ================="
curl -s -X POST "$BASE_URL/royalties" \
     -H "Content-Type: application/json" \
     -d "{
           \"orderId\": \"$ORDER_ID\",
           \"bookId\": \"B1\",
           \"authorId\": \"A1\",
           \"region\": \"UK\",
           \"royaltyAmount\": 5.00,
           \"totalSaleAmount\": 50.00,
           \"status\": \"PENDING\"
         }"

echo ""
echo "================= STEP 6: Fetch Royalty by OrderId ================="
curl -s "$BASE_URL/royalties/order/$ORDER_ID"

echo ""
echo "================= STEP 7: Fetch All Orders for Author ================="
curl -s "$BASE_URL/orders/author/A1"

echo ""
echo "================= FLOW COMPLETED ================="

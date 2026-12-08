#!/bin/bash
set -euo pipefail

TABLE_NAME="tracking-events"

if awslocal dynamodb describe-table --table-name "$TABLE_NAME" >/dev/null 2>&1; then
  echo "DynamoDB table '$TABLE_NAME' already exists."
else
  echo "Creating DynamoDB table '$TABLE_NAME'..."

  awslocal dynamodb create-table \
    --table-name "$TABLE_NAME" \
    --attribute-definitions \
      AttributeName=customerOrderKey,AttributeType=S \
      AttributeName=eventKey,AttributeType=S \
    --key-schema \
      AttributeName=customerOrderKey,KeyType=HASH \
      AttributeName=eventKey,KeyType=RANGE \
    --billing-mode PAY_PER_REQUEST

  awslocal dynamodb wait table-exists --table-name "$TABLE_NAME"
  echo "DynamoDB table '$TABLE_NAME' is ready."
fi

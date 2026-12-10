
# 1. Dead Letter Queue
resource "aws_sqs_queue" "employee_document_dlq" {
  name = "${var.project_name}-${var.environment}-document-dlq"

  message_retention_seconds = 1209600

  sqs_managed_sse_enabled = true
}


# 2. Main Employee Document Events Queue
resource "aws_sqs_queue" "employee_document_events" {
  name = "${var.project_name}-${var.environment}-document-events"

  visibility_timeout_seconds = 60
  message_retention_seconds  = 345600
  receive_wait_time_seconds  = 20

  sqs_managed_sse_enabled = true

  redrive_policy = jsonencode({
    deadLetterTargetArn = aws_sqs_queue.employee_document_dlq.arn
    maxReceiveCount     = 3
  })
}


# 3. Allow Main Queue to Send Failed Messages to DLQ
resource "aws_sqs_queue_redrive_allow_policy" "employee_document_dlq" {
  queue_url = aws_sqs_queue.employee_document_dlq.id

  redrive_allow_policy = jsonencode({
    redrivePermission = "byQueue"
    sourceQueueArns   = [aws_sqs_queue.employee_document_events.arn]
  })
}


# 4. Allow S3 to Send Notifications to Main Queue
resource "aws_sqs_queue_policy" "allow_s3_notifications" {
  queue_url = aws_sqs_queue.employee_document_events.id

  policy = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect = "Allow"

        Principal = {
          Service = "s3.amazonaws.com"
        }

        Action = "sqs:SendMessage"

        Resource = aws_sqs_queue.employee_document_events.arn

        Condition = {
          ArnEquals = {
            "aws:SourceArn" = aws_s3_bucket.employee_documents.arn
          }
        }
      }
    ]
  })
}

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

resource "aws_sqs_queue" "employee_document_dlq" {
  name = "${var.project_name}-${var.environment}-document-dlq"

  message_retention_seconds = 1209600

  sqs_managed_sse_enabled = true

  redrive_allow_policy = jsonencode({
    redrivePermission = "byQueue"
    sourceQueueArns   = [aws_sqs_queue.employee_document_events.arn]
  })
}
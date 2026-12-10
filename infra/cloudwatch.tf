# 1. Dead Letter Queue Alarm

resource "aws_cloudwatch_metric_alarm" "employee_document_dlq_alarm" {
  alarm_name        = "${var.project_name}-${var.environment}-document-dlq-alarm"
  alarm_description = "Alerts when messages enter the employee document DLQ"

  namespace   = "AWS/SQS"
  metric_name = "ApproximateNumberOfMessagesVisible"

  dimensions = {
    QueueName = aws_sqs_queue.employee_document_dlq.name
  }

  statistic           = "Maximum"
  period              = 60
  evaluation_periods  = 1
  threshold           = 0
  comparison_operator = "GreaterThanThreshold"

  treat_missing_data = "notBreaching"

  alarm_actions = [
    aws_sns_topic.ops_alerts.arn
  ]
}


# 2. Oldest Message Age Alarm

resource "aws_cloudwatch_metric_alarm" "employee_document_message_age_alarm" {
  alarm_name        = "${var.project_name}-${var.environment}-document-message-age-alarm"
  alarm_description = "Alerts when the oldest document event waits longer than 5 minutes"

  namespace   = "AWS/SQS"
  metric_name = "ApproximateAgeOfOldestMessage"

  dimensions = {
    QueueName = aws_sqs_queue.employee_document_events.name
  }

  statistic           = "Maximum"
  period              = 60
  evaluation_periods  = 1
  threshold           = 300
  comparison_operator = "GreaterThanThreshold"

  treat_missing_data = "notBreaching"

  alarm_actions = [
    aws_sns_topic.ops_alerts.arn
  ]
}
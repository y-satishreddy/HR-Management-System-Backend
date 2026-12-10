resource "aws_iam_policy" "employee_document_s3_policy" {
  name        = "${var.project_name}-${var.environment}-document-s3-policy"
  description = "Allows Employee Service to manage employee documents in S3"

  policy = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect = "Allow"

        Action = [
          "s3:PutObject",
          "s3:GetObject",
          "s3:DeleteObject",
          "s3:PutObjectTagging"
        ]

        Resource = "${aws_s3_bucket.employee_documents.arn}/*"
        }, {
        Effect = "Allow"

        Action = [
          "sqs:ReceiveMessage",
          "sqs:DeleteMessage",
          "sqs:GetQueueAttributes",
          "sqs:ChangeMessageVisibility"
        ]

        Resource = aws_sqs_queue.employee_document_events.arn
      }
    ]
  })
}
data "aws_iam_policy_document" "ecs_task_assume_role" {
  statement {
    effect = "Allow"

    principals {
      type        = "Service"
      identifiers = ["ecs-tasks.amazonaws.com"]
    }

    actions = ["sts:AssumeRole"]
  }
}
resource "aws_iam_role" "employee_service_role" {
  name               = "${var.project_name}-${var.environment}-employee-service-role"
  assume_role_policy = data.aws_iam_policy_document.ecs_task_assume_role.json
}
resource "aws_iam_role_policy_attachment" "employee_service_policy_attachment" {
  role       = aws_iam_role.employee_service_role.name
  policy_arn = aws_iam_policy.employee_document_s3_policy.arn
}
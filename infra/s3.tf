# 1. Employee Documents Bucket

resource "aws_s3_bucket" "employee_documents" {
  bucket = "employee-management-dev-documents-sm2026"
}


# 2. Enable Versioning

resource "aws_s3_bucket_versioning" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  versioning_configuration {
    status = "Enabled"
  }
}


# 3. Block Public Access

resource "aws_s3_bucket_public_access_block" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}


# 4. Configure Server-Side Encryption

resource "aws_s3_bucket_server_side_encryption_configuration" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}


# 5. Enforce Bucket Ownership

resource "aws_s3_bucket_ownership_controls" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    object_ownership = "BucketOwnerEnforced"
  }
}


# 6. Lifecycle Configuration

resource "aws_s3_bucket_lifecycle_configuration" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  # Archive documents after 365 days
  rule {
    id     = "archive-old-documents"
    status = "Enabled"

    filter {}

    transition {
      days          = 365
      storage_class = "GLACIER"
    }
  }

  # Expire deleted documents after 30 days
  rule {
    id     = "expire-deleted-documents"
    status = "Enabled"

    filter {
      tag {
        key   = "status"
        value = "DELETED"
      }
    }

    expiration {
      days = 30
    }

    noncurrent_version_expiration {
      noncurrent_days = 30
    }
  }
}


# 7. Send S3 Upload Events to SQS

resource "aws_s3_bucket_notification" "employee_document_events" {
  bucket = aws_s3_bucket.employee_documents.id

  queue {
    queue_arn = aws_sqs_queue.employee_document_events.arn
    events    = ["s3:ObjectCreated:*"]
  }

  depends_on = [
    aws_sqs_queue_policy.allow_s3_notifications
  ]
}
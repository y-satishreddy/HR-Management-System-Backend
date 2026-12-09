resource "aws_s3_bucket" "employee_documents" {
  bucket = "employee-management-dev-documents-sm2026"
}
resource "aws_s3_bucket_versioning" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  versioning_configuration {
    status = "Enabled"
  }
}
resource "aws_s3_bucket_public_access_block" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
resource "aws_s3_bucket_server_side_encryption_configuration" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}
resource "aws_s3_bucket_ownership_controls" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    object_ownership = "BucketOwnerEnforced"
  }
}
resource "aws_s3_bucket_lifecycle_configuration" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    id     = "archive-old-documents"
    status = "Enabled"

    filter {}

    transition {
      days          = 365
      storage_class = "GLACIER"
    }
  }
}
resource "aws_s3_bucket_ownership_controls" "employee_documents" {
  bucket = aws_s3_bucket.employee_documents.id

  rule {
    object_ownership = "BucketOwnerEnforced"
  }
}
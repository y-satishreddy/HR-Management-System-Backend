variable "project_name" {
  description = "Name of our project"
  type        = string
  default     = "employee-management"
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "dev"
}

variable "notification_email" {
  description = "Email address for operational alerts"
  type        = string
}
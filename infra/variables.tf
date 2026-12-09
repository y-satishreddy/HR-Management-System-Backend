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
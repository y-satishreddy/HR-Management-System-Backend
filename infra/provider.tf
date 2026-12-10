terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
    awscc = {
      source  = "hashicorp/awscc"
      version = "1.75.0"
    }
  }
}

provider "aws" {
  region = "ap-southeast-2"
}
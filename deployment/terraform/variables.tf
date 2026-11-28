variable "aws_region" {
  description = "AWS region to deploy the AgriTech EC2 host"
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Project prefix for AWS resource names"
  type        = string
  default     = "agritech-platform"
}

variable "instance_type" {
  description = "EC2 instance type (t3.medium or larger recommended for 5 Spring Boot services + MySQL)"
  type        = string
  default     = "t3.medium"
}

variable "key_name" {
  description = "Optional existing AWS EC2 Key Pair name for SSH access"
  type        = string
  default     = ""
}

variable "allowed_ssh_cidr" {
  description = "CIDR block allowed for SSH access"
  type        = string
  default     = "0.0.0.0/0"
}

variable "git_repo_url" {
  description = "Git repository URL containing agritech-platform to auto-start on boot"
  type        = string
  default     = ""
}

variable "mail_username" {
  description = "Gmail address for SMTP email verification and crop alerts"
  type        = string
  default     = ""
}

variable "mail_password" {
  description = "Gmail App Password for SMTP"
  type        = string
  sensitive   = true
  default     = ""
}

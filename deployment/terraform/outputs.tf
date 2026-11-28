output "ec2_public_ip" {
  description = "Public IP address of the AgriTech host"
  value       = aws_instance.agritech_host.public_ip
}

output "api_gateway_url" {
  description = "Base URL of the AgriTech API Gateway"
  value       = "http://${aws_instance.agritech_host.public_ip}:8080"
}

output "eureka_dashboard_url" {
  description = "URL of the Netflix Eureka Service Registry Dashboard"
  value       = "http://${aws_instance.agritech_host.public_ip}:8761"
}

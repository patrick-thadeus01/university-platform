output "public_ip" {
  description = "Adresse publique du serveur (change si vous arretez puis redemarrez l'instance)"
  value       = aws_instance.platform.public_ip
}

output "ssh_command" {
  description = "Commande de connexion"
  value       = "ssh -i ~/.ssh/univ-platform ec2-user@${aws_instance.platform.public_ip}"
}

output "gateway_url" {
  description = "URL du gateway"
  value       = "http://${aws_instance.platform.public_ip}:8080"
}

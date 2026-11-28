# Reseau par defaut du compte : evite de creer un VPC, un NAT ou un load balancer (couteux, hors besoin)
data "aws_vpc" "default" {
  default = true
}

data "aws_subnets" "default" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.default.id]
  }
}

# Pare-feu : seuls SSH (votre IP) et le gateway (8080) sont ouverts. Aucun autre port.
resource "aws_security_group" "platform" {
  name_prefix = "${var.project_name}-"
  description = "SSH depuis une IP unique et gateway 8080"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "SSH depuis mon IP"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = [var.my_ip_cidr]
  }

  ingress {
    description = "Gateway (HTTP)"
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    description = "Sortie libre"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  lifecycle {
    create_before_destroy = true
  }
}

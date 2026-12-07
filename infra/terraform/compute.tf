# Derniere image Amazon Linux 2023 (x86_64) publiee par AWS.
# Lue via EC2 (DescribeImages) : aucun droit supplementaire (SSM) n'est necessaire.
data "aws_ami" "al2023" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-2023.*-x86_64"]
  }

  filter {
    name   = "architecture"
    values = ["x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

resource "aws_key_pair" "deployer" {
  key_name   = "${var.project_name}-key"
  public_key = file(pathexpand(var.public_key_path))
}

resource "aws_instance" "platform" {
  ami                         = data.aws_ami.al2023.id
  instance_type               = var.instance_type
  subnet_id                   = data.aws_subnets.default.ids[var.subnet_index]
  vpc_security_group_ids      = [aws_security_group.platform.id]
  key_name                    = aws_key_pair.deployer.key_name
  associate_public_ip_address = true

  # Prepare Docker, Compose et le swap au premier demarrage (ne lance PAS la plateforme)
  user_data                   = file("${path.module}/user_data.sh.tftpl")
  user_data_replace_on_change = true

  metadata_options {
    http_endpoint = "enabled"
    http_tokens   = "required" # IMDSv2 obligatoire
  }

  root_block_device {
    volume_type = "gp3"
    volume_size = var.root_volume_gb
    encrypted   = true
  }

  tags = {
    Name = "${var.project_name}-server"
  }
}

variable "region" {
  description = "Region de votre projet AWS. Compte nouvelle experience ouvert au Cameroun : eu-north-1 (Stockholm), imposee. Compte classique : eu-west-3 (Paris) possible."
  type        = string
  default     = "eu-north-1"
}

variable "aws_profile" {
  description = "Profil AWS CLI cree avec : aws configure --profile univ"
  type        = string
  default     = "univ"
}

variable "project_name" {
  description = "Nom du projet (prefixe des ressources)"
  type        = string
  default     = "university-platform"
}

variable "instance_type" {
  description = "Type d'instance : doit etre x86 (le CI construit des images amd64) et eligible au plan gratuit"
  type        = string
  default     = "c7i-flex.large"
}

variable "my_ip_cidr" {
  description = "Votre adresse IP publique au format x.x.x.x/32 (curl https://checkip.amazonaws.com). Sert a limiter SSH."
  type        = string

  validation {
    condition     = can(regex("^[0-9]{1,3}(\\.[0-9]{1,3}){3}/32$", var.my_ip_cidr))
    error_message = "my_ip_cidr doit etre une adresse unique au format x.x.x.x/32 (jamais 0.0.0.0/0)."
  }
}

variable "public_key_path" {
  description = "Chemin de la cle SSH PUBLIQUE (ssh-keygen -t ed25519 -f ~/.ssh/univ-platform)"
  type        = string
  default     = "~/.ssh/univ-platform.pub"
}

variable "root_volume_gb" {
  description = "Taille du disque racine (gp3)"
  type        = number
  default     = 20
}

variable "subnet_index" {
  description = "Indice du sous-reseau par defaut a utiliser. Changer (1, 2...) si le type d'instance n'est pas disponible dans cette zone."
  type        = number
  default     = 0
}

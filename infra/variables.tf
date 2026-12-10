variable "atlas_public_key" {
  description = "Clave pública de la API de MongoDB Atlas. Llega por TF_VAR_atlas_public_key."
  type        = string
  sensitive   = true
}

variable "atlas_private_key" {
  description = "Clave privada de la API de MongoDB Atlas. Llega por TF_VAR_atlas_private_key."
  type        = string
  sensitive   = true
}

variable "org_id" {
  description = "Identificador de la organización de Atlas. Llega por TF_VAR_org_id."
  type        = string
}

variable "project_name" {
  description = "Proyecto de Atlas que agrupa el clúster."
  type        = string
  default     = "franchise-api"
}

variable "cluster_name" {
  description = "Nombre del clúster M0."
  type        = string
  default     = "franchise-api"
}

variable "region_name" {
  description = "Región del proveedor de respaldo. M0 usa un inquilino compartido."
  type        = string
  default     = "US_EAST_1"
}

variable "db_username" {
  description = "Usuario de la base franchises."
  type        = string
  default     = "franchise-api"
}

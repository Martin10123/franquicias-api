resource "mongodbatlas_project" "this" {
  name   = var.project_name
  org_id = var.org_id
}

resource "random_password" "db" {
  length  = 24
  special = false
}

resource "mongodbatlas_advanced_cluster" "this" {
  project_id   = mongodbatlas_project.this.id
  name         = var.cluster_name
  cluster_type = "REPLICASET"

  replication_specs = [{
    region_configs = [{
      provider_name         = "TENANT"
      backing_provider_name = "AWS"
      region_name           = var.region_name
      priority              = 7

      electable_specs = {
        instance_size = "M0"
      }
    }]
  }]
}

resource "mongodbatlas_database_user" "app" {
  project_id         = mongodbatlas_project.this.id
  username           = var.db_username
  password           = random_password.db.result
  auth_database_name = "admin"

  roles {
    role_name     = "readWrite"
    database_name = "franchises"
  }
}

# Render gratis no publica una IP de salida fija, así que el clúster
# acepta cualquier origen. La contraseña y las claves de API no van al repo.
resource "mongodbatlas_project_ip_access_list" "render" {
  project_id = mongodbatlas_project.this.id
  cidr_block = "0.0.0.0/0"
  comment    = "Render free tier has no fixed egress IP"
}

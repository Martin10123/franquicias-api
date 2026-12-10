output "project_id" {
  description = "Proyecto de Atlas."
  value       = mongodbatlas_project.this.id
}

output "mongodb_uri" {
  description = "URI para MONGODB_URI en Render. Incluye la base franchises."
  value = format(
    "mongodb+srv://%s:%s@%s/franchises?retryWrites=true&w=majority",
    var.db_username,
    random_password.db.result,
    replace(mongodbatlas_advanced_cluster.this.connection_strings.standard_srv, "mongodb+srv://", "")
  )
  sensitive = true
}

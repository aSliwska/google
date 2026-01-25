terraform {
  required_providers {
    google = {
      source = "hashicorp/google"
    }
  }
}

variable "project_id" {
  type        = string
  default     = "analog-ace-474010-u9"
}
variable "project_number" {
  type        = string
  default     = "133382123447"
}
variable "user_database_password" {
  type        = string
}
variable "card_database_password" {
  type        = string
}
variable "frog_database_password" {
  type        = string
}
variable "jwt_secret" {
  type        = string
}
variable "zabix_admin_password" {
  type        = string
}
variable "zabix_automation_password" {
  type        = string
}

provider "google" {
  project = "${var.project_id}"
  region  = "us-central1"
  zone    = "us-central1-c"
}

#################

# Enable APIs
# resource "google_project_service" "secretmanager_api" {
#   service            = "secretmanager.googleapis.com"
#   disable_on_destroy = false
# }
# resource "google_project_service" "sqladmin_api" {
#   service            = "sqladmin.googleapis.com"
#   disable_on_destroy = false
# }
# resource "google_project_service" "cloudrun_api" {
#   service            = "run.googleapis.com"
#   disable_on_destroy = false
# }
# resource "google_project_service" "cloudresourcemanager_api" {
#   service            = "cloudresourcemanager.googleapis.com"
#   disable_on_destroy = false
# }

#################

# secrets
resource "google_secret_manager_secret" "user_database_password" {
  secret_id = "user-database-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "user_database_password" {
  secret  = "user-database-password"
  secret_data = "${var.user_database_password}"
  depends_on = [google_secret_manager_secret.user_database_password]
}
resource "google_secret_manager_secret_iam_member" "user_database_password" {
  secret_id = google_secret_manager_secret.user_database_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.user_database_password]
}
###
resource "google_secret_manager_secret" "card_database_password" {
  secret_id = "card-database-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "card_database_password" {
  secret  = "card-database-password"
  secret_data = "${var.card_database_password}"
  depends_on = [google_secret_manager_secret.card_database_password]
}
resource "google_secret_manager_secret_iam_member" "card_database_password" {
  secret_id = google_secret_manager_secret.card_database_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.card_database_password]
}
###
resource "google_secret_manager_secret" "frog_database_password" {
  secret_id = "frog-database-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "frog_database_password" {
  secret  = "frog-database-password"
  secret_data = "${var.frog_database_password}"
  depends_on = [google_secret_manager_secret.frog_database_password]
}
resource "google_secret_manager_secret_iam_member" "frog_database_password" {
  secret_id = google_secret_manager_secret.frog_database_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.frog_database_password]
}
###
resource "google_secret_manager_secret" "jwt_secret" {
  secret_id = "jwt-secret"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "jwt_secret" {
  secret  = "jwt-secret"
  secret_data = "${var.jwt_secret}"
  depends_on = [google_secret_manager_secret.jwt_secret]
}
resource "google_secret_manager_secret_iam_member" "jwt_secret" {
  secret_id = google_secret_manager_secret.jwt_secret.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.jwt_secret]
}
###
resource "google_secret_manager_secret" "zabix_admin_password" {
  secret_id = "zabix-admin-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "zabix_admin_password" {
  secret  = "zabix-admin-password"
  secret_data = "${var.zabix_admin_password}"
  depends_on = [google_secret_manager_secret.zabix_admin_password]
}
resource "google_secret_manager_secret_iam_member" "zabix_admin_password" {
  secret_id = google_secret_manager_secret.zabix_admin_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.zabix_admin_password]
}
###
resource "google_secret_manager_secret" "zabix_automation_password" {
  secret_id = "zabix-automation-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "zabix_automation_password" {
  secret  = "zabix-automation-password"
  secret_data = "${var.zabix_automation_password}"
  depends_on = [google_secret_manager_secret.zabix_automation_password]
}
resource "google_secret_manager_secret_iam_member" "zabix_automation_password" {
  secret_id = google_secret_manager_secret.zabix_automation_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.zabix_automation_password]
}

#################

# Creates SQL instance
resource "google_sql_database_instance" "user_database" {
  name             = "user-database-instance"
  region           = "us-central1"
  database_version = "POSTGRES_17"
  root_password    = google_secret_manager_secret_version.user_database_password.secret_data

  settings {
    tier = "db-f1-micro"
    edition  = "ENTERPRISE"
    password_validation_policy {
      min_length                  = 6
      complexity                  = "COMPLEXITY_DEFAULT"
      reuse_interval              = 2
      disallow_username_substring = true
      enable_password_policy      = true
    }
  }
  
  deletion_protection = false
  # depends_on          = [google_project_service.sqladmin_api]
}
resource "google_sql_database" "user_database" {
    name="zabix"
    instance=google_sql_database_instance.user_database.name
    deletion_policy = "ABANDON"
    depends_on = [google_sql_database_instance.user_database]
}
resource "google_sql_user" "user_database" {
  name     = "zabix"
  instance = google_sql_database_instance.user_database.name
  password = var.user_database_password
  deletion_policy = "ABANDON"
  depends_on = [google_sql_database_instance.user_database]
}
###
resource "google_sql_database_instance" "card_database" {
  name             = "card-database-instance"
  region           = "us-central1"
  database_version = "POSTGRES_17"
  root_password    = google_secret_manager_secret_version.card_database_password.secret_data

  settings {
    tier = "db-f1-micro"
    edition  = "ENTERPRISE"
    password_validation_policy {
      min_length                  = 6
      complexity                  = "COMPLEXITY_DEFAULT"
      reuse_interval              = 2
      disallow_username_substring = true
      enable_password_policy      = true
    }
  }
  
  deletion_protection = false
  # depends_on          = [google_project_service.sqladmin_api]
}
resource "google_sql_database" "card_database" {
    name="zabix"
    instance=google_sql_database_instance.card_database.name
    deletion_policy = "ABANDON"
    depends_on = [google_sql_database_instance.card_database]
}
resource "google_sql_user" "card_database" {
  name     = "zabix"
  instance = google_sql_database_instance.card_database.name
  password = var.card_database_password
  deletion_policy = "ABANDON"
  depends_on = [google_sql_database_instance.user_database]
}
###
resource "google_sql_database_instance" "frog_database" {
  name             = "frog-database-instance"
  region           = "us-central1"
  database_version = "POSTGRES_17"
  root_password    = google_secret_manager_secret_version.frog_database_password.secret_data

  settings {
    tier = "db-f1-micro"
    edition  = "ENTERPRISE"
    password_validation_policy {
      min_length                  = 6
      complexity                  = "COMPLEXITY_DEFAULT"
      reuse_interval              = 2
      disallow_username_substring = true
      enable_password_policy      = true
    }
  }
  
  deletion_protection = false
  # depends_on          = [google_project_service.sqladmin_api]
}
resource "google_sql_database" "frog_database" {
    name="zabix"
    instance=google_sql_database_instance.frog_database.name
    deletion_policy = "ABANDON"
    depends_on = [google_sql_database_instance.frog_database]
}
resource "google_sql_user" "frog_database" {
  name     = "zabix"
  instance = google_sql_database_instance.frog_database.name
  password = var.frog_database_password
  deletion_policy = "ABANDON"
  depends_on = [google_sql_database_instance.frog_database]
}

#################

# create bucket
resource "google_storage_bucket" "frog_bucket" {
  name     = "${var.project_id}-zabix-frog-bucket-4yt3it"
  location = "US"
  force_destroy = true

  website {
    main_page_suffix = "index.html"
    not_found_page   = "404.html"
  }
}
resource "google_storage_bucket_iam_member" "frog_bucket" {
  bucket   = google_storage_bucket.frog_bucket.name
  role     = "roles/storage.objectViewer"
  member   = "allUsers"
}

#################

# prometheus
resource "google_secret_manager_secret" "prometheus_config" {
  secret_id = "prometheus-config"
  replication {
    auto {}
  }
}
resource "google_secret_manager_secret_version" "prometheus_config" {
  secret  = "prometheus-config"
  secret_data = yamlencode({
    apiVersion = "monitoring.googleapis.com/v1beta"
    kind = "RunMonitoring"
    metadata = {
      name = "zabix-sidecar"
    }
    spec = {
      endpoints = [{
        port = "8443"
        path = "/api/actuator/prometheus"
        interval = "10s"
      }]
    }
  })
  depends_on = [google_secret_manager_secret.prometheus_config]
}
resource "google_secret_manager_secret_iam_member" "prometheus_config" {
  secret_id = google_secret_manager_secret.prometheus_config.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.prometheus_config]
}

#################

# create cloud run instance
resource "google_cloud_run_v2_service" "user_service" {
  name     = "user-service"
  location = "us-central1"
  deletion_protection = false
  invoker_iam_disabled = true

  template {
    containers {
      image = "us-central1-docker.pkg.dev/analog-ace-474010-u9/zabix/zabix-microservice-user:latest"
      
      ports {
          container_port = 8443
      }

      env {
        name  = "ZABIX_USER_POSTGRES_CONNECTION_URL"
        value = "jdbc:postgresql:///${google_sql_database.user_database.name}?cloudSqlInstance=${google_sql_database_instance.user_database.connection_name}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
      }
      env {
        name  = "ZABIX_CARD_SERVICE_URL"
        value = "https://card-service-${var.project_number}.us-central1.run.app/"
      }

      volume_mounts {
        name       = "cloudsql"
        mount_path = "/cloudsql"
      }
      volume_mounts {
        name       = "database_password"
        mount_path = "/run/secrets/zabix_postgres_password"
      }
      volume_mounts {
        name       = "jwt_secret"
        mount_path = "/run/secrets/zabix_jwt_secret"
      }
      volume_mounts {
        name       = "zabix_admin_password"
        mount_path = "/run/secrets/zabix_admin_password"
      }
      volume_mounts {
        name       = "zabix_automation_password"
        mount_path = "/run/secrets/zabix_automation_password"
      }
    }
    containers {
      name  = "prometheus"
      image = "us-docker.pkg.dev/cloud-ops-agents-artifacts/cloud-run-gmp-sidecar/cloud-run-gmp-sidecar:latest"

      volume_mounts {
        name       = "prometheus-config"
        mount_path = "/etc/rungmp"
      }
    }
    volumes {
      name = "prometheus-config"
      secret {
        secret = google_secret_manager_secret.prometheus_config.secret_id
        items {
          version  = "latest"
          path = "config.yaml"
        }
      }
    }
    volumes {
      name = "cloudsql"
      cloud_sql_instance {
        instances = [google_sql_database_instance.user_database.connection_name]
      }
    }
    volumes {
      name = "database_password"
      secret {
        secret = google_secret_manager_secret.user_database_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "jwt_secret"
      secret {
        secret = google_secret_manager_secret.jwt_secret.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "zabix_admin_password"
      secret {
        secret = google_secret_manager_secret.zabix_admin_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "zabix_automation_password"
      secret {
        secret = google_secret_manager_secret.zabix_automation_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
  }
  client     = "terraform"
  # depends_on = [google_project_service.secretmanager_api, google_project_service.cloudrun_api, google_project_service.sqladmin_api]
}
###
resource "google_cloud_run_v2_service" "card_service" {
  name     = "card-service"
  location = "us-central1"
  deletion_protection = false
  invoker_iam_disabled = true

  template {
    containers {
      image = "us-central1-docker.pkg.dev/analog-ace-474010-u9/zabix/zabix-microservice-card:latest"
      
      ports {
          container_port = 8443
      }

      env {
        name  = "ZABIX_CARD_POSTGRES_CONNECTION_URL"
        value = "jdbc:postgresql:///${google_sql_database.card_database.name}?cloudSqlInstance=${google_sql_database_instance.card_database.connection_name}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
      }
      env {
        name  = "ZABIX_USER_SERVICE_URL"
        value = "https://user-service-${var.project_number}.us-central1.run.app/"
      }
      env {
        name  = "ZABIX_FROG_SERVICE_URL"
        value = "https://frog-service-${var.project_number}.us-central1.run.app/"
      }

      volume_mounts {
        name       = "cloudsql"
        mount_path = "/cloudsql"
      }
      volume_mounts {
        name       = "database_password"
        mount_path = "/run/secrets/zabix_postgres_password"
      }
      volume_mounts {
        name       = "jwt_secret"
        mount_path = "/run/secrets/zabix_jwt_secret"
      }
      volume_mounts {
        name       = "zabix_automation_password"
        mount_path = "/run/secrets/zabix_automation_password"
      }
    }
    containers {
      name  = "prometheus"
      image = "us-docker.pkg.dev/cloud-ops-agents-artifacts/cloud-run-gmp-sidecar/cloud-run-gmp-sidecar:latest"

      volume_mounts {
        name       = "prometheus-config"
        mount_path = "/etc/rungmp"
      }
    }
    volumes {
      name = "prometheus-config"
      secret {
        secret = google_secret_manager_secret.prometheus_config.secret_id
        items {
          version  = "latest"
          path = "config.yaml"
        }
      }
    }
    volumes {
      name = "cloudsql"
      cloud_sql_instance {
        instances = [google_sql_database_instance.card_database.connection_name]
      }
    }
    volumes {
      name = "database_password"
      secret {
        secret = google_secret_manager_secret.card_database_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "jwt_secret"
      secret {
        secret = google_secret_manager_secret.jwt_secret.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "zabix_automation_password"
      secret {
        secret = google_secret_manager_secret.zabix_automation_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
  }
  client     = "terraform"
  # depends_on = [google_project_service.secretmanager_api, google_project_service.cloudrun_api, google_project_service.sqladmin_api]
}
###
resource "google_cloud_run_v2_service" "frog_service" {
  name     = "frog-service"
  location = "us-central1"
  deletion_protection = false
  invoker_iam_disabled = true

  template {
    execution_environment = "EXECUTION_ENVIRONMENT_GEN2"

    containers {
      image = "us-central1-docker.pkg.dev/analog-ace-474010-u9/zabix/zabix-microservice-frog:latest"
      
      ports {
          container_port = 8443
      }

      env {
        name  = "ZABIX_FROG_POSTGRES_CONNECTION_URL"
        value = "jdbc:postgresql:///${google_sql_database.frog_database.name}?cloudSqlInstance=${google_sql_database_instance.frog_database.connection_name}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
      }
      env {
        name  = "ZABIX_USER_SERVICE_URL"
        value = "https://user-service-${var.project_number}.us-central1.run.app/"
      }
      env {
        name  = "ZABIX_GOOGLE_FROG_IMAGE_BUCKET_URL"
        value = "https://storage.googleapis.com/${google_storage_bucket.frog_bucket.name}"
      }

      volume_mounts {
        name       = "cloudsql"
        mount_path = "/cloudsql"
      }
      volume_mounts {
        name       = "image-bucket"
        mount_path = "/mnt/image-bucket"
      }
      volume_mounts {
        name       = "database_password"
        mount_path = "/run/secrets/zabix_postgres_password"
      }
      volume_mounts {
        name       = "jwt_secret"
        mount_path = "/run/secrets/zabix_jwt_secret"
      }
      volume_mounts {
        name       = "zabix_automation_password"
        mount_path = "/run/secrets/zabix_automation_password"
      }
    }
    containers {
      name  = "prometheus"
      image = "us-docker.pkg.dev/cloud-ops-agents-artifacts/cloud-run-gmp-sidecar/cloud-run-gmp-sidecar:latest"

      volume_mounts {
        name       = "prometheus-config"
        mount_path = "/etc/rungmp"
      }
    }
    volumes {
      name = "prometheus-config"
      secret {
        secret = google_secret_manager_secret.prometheus_config.secret_id
        items {
          version  = "latest"
          path = "config.yaml"
        }
      }
    }
    volumes {
      name = "cloudsql"
      cloud_sql_instance {
        instances = [google_sql_database_instance.frog_database.connection_name]
      }
    }
    volumes {
      name = "image-bucket"
      gcs {
        bucket    = google_storage_bucket.frog_bucket.name
        read_only = false
      }
    }
    volumes {
      name = "database_password"
      secret {
        secret = google_secret_manager_secret.frog_database_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "jwt_secret"
      secret {
        secret = google_secret_manager_secret.jwt_secret.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
    volumes {
      name = "zabix_automation_password"
      secret {
        secret = google_secret_manager_secret.zabix_automation_password.secret_id
        items {
          version = "latest"
          path    = "value"
        }
      }
    }
  }
  client     = "terraform"
  # depends_on = [google_project_service.secretmanager_api, google_project_service.cloudrun_api, google_project_service.sqladmin_api]
}

#################

# monitoring
resource "google_monitoring_dashboard" "user_service" {
  dashboard_json = templatefile("dashboards/metrics.json.tftpl", {})
}

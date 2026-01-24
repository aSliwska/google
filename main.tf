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
variable "database_password" {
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
resource "google_secret_manager_secret" "database_password" {
  secret_id = "database-password"
  replication {
    auto {}
  }
  # depends_on = [google_project_service.secretmanager_api]
}
resource "google_secret_manager_secret_version" "database_password" {
  secret  = "database-password"
  secret_data = "${var.database_password}"
  depends_on = [google_secret_manager_secret.database_password]
}
resource "google_secret_manager_secret_iam_member" "secretaccess_compute_dbuser" {
  secret_id = google_secret_manager_secret.database_password.secret_id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${var.project_number}-compute@developer.gserviceaccount.com"
  depends_on = [google_secret_manager_secret.database_password]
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
  root_password    = google_secret_manager_secret_version.database_password.secret_data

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
  password = var.database_password
  deletion_policy = "ABANDON"
  depends_on = [google_sql_database_instance.user_database]
}

#################

# create bucket
# resource "google_storage_bucket" "frog_bucket" {
#   name     = "${var.project_id}-zabix-frog-bucket-4yt3it"
#   location = "US"

#   website {
#     main_page_suffix = "index.html"
#     not_found_page   = "404.html"
#   }
# }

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
        value = "https://example.com" # TODO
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
    volumes {
      name = "cloudsql"
      cloud_sql_instance {
        instances = [google_sql_database_instance.user_database.connection_name]
      }
    }
    volumes {
      name = "database_password"
      secret {
        secret = google_secret_manager_secret.database_password.secret_id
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
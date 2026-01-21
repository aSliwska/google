terraform {
  required_providers {
    google = {
      source = "hashicorp/google"
    }
  }
}

provider "google" {
  project = "analog-ace-474010-u9"
  region  = "us-central1"
  zone    = "us-central1-c"
}

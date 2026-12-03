#!/usr/bin/env bash
# Instala Docker Engine + Compose en Ubuntu 24.04 (repositorio oficial de Docker).
# Uso:  bash install-docker.sh      (despues cierre la sesion SSH y vuelva a entrar)
set -euo pipefail

if command -v docker >/dev/null 2>&1; then
  echo "Docker ya esta instalado: $(docker --version)"
  exit 0
fi

sudo apt-get update
sudo apt-get install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "${UBUNTU_CODENAME:-$VERSION_CODENAME}") stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list >/dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo systemctl enable --now docker
sudo usermod -aG docker "$USER"

echo
echo "Docker instalado. CIERRE la sesion SSH y vuelva a entrar para usar docker sin sudo."

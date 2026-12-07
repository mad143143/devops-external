# PulseOps

Cloud-Native API Monitoring and Incident Management Platform.

PulseOps registers APIs, checks their health on a schedule, opens an incident when a service goes down, resolves it on recovery, and shows everything on a React dashboard.

## Stack
Java 17, Spring Boot, PostgreSQL, React (Vite), Docker, Kubernetes (Minikube), Jenkins, Prometheus, Grafana

## Run locally with Docker
Run docker compose up -d --build, then open http://localhost:3000

## Run on Kubernetes (Minikube)
Build the images, load them with minikube image load, then run kubectl apply -f kubernetes/pulseops.yaml

## Status
Done: backend, health checker, incidents, dashboard, Docker, Kubernetes deployment.
In progress: Ingress, HPA, Jenkins CI/CD, Prometheus and Grafana.

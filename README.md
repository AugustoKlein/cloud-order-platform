# Cloud Order Platform ☁️

A cloud-native order management platform built with Java, Spring Boot, Node.js, NestJS, and AWS.

The project implements a microservices architecture with asynchronous communication, containerization, Infrastructure as Code, automated testing, and CI/CD.

## Architecture

The platform consists of two independent services:

- **Order API:** Spring Boot REST API responsible for order management.
- **Notification Worker:** NestJS service responsible for asynchronous event processing.

Services communicate through AWS SQS, while PostgreSQL stores application data.

### Architecture Diagram

```mermaid
flowchart TD
    Client[Client]
    ALB[AWS Application Load Balancer]

    subgraph AWS["AWS Cloud"]
        subgraph ECS["Amazon ECS - Fargate"]
            API[Order API<br/>Spring Boot]
            Worker[Notification Worker<br/>NestJS]
            Publisher[Outbox Publisher]
        end

        DB[(Amazon RDS<br/>PostgreSQL)]
        SQS[Amazon SQS]
        DLQ[Amazon SQS<br/>Dead Letter Queue]
        ECR[Amazon ECR]
        CW[Amazon CloudWatch]
    end

    Client -->|HTTPS| ALB
    ALB --> API
    API -->|Create Order + Outbox Event| DB
    DB -->|Read Pending Events| Publisher
    Publisher -->|Publish Events| SQS
    SQS -->|Consume Events| Worker
    Worker -->|Process Notification| Worker
    SQS -->|Repeated Failures| DLQ

    API -.-> CW
    Worker -.-> CW
    Publisher -.-> CW
    ECR -.->|Container Images| ECS
```

### Key Components

| Component | Responsibility |
|---|---|
| Spring Boot | Order management REST API |
| NestJS | Asynchronous notification processing |
| PostgreSQL | Application persistence |
| AWS SQS | Event messaging |
| AWS SQS DLQ | Failed message handling |
| Docker | Application containerization |
| AWS ECR | Container image registry |
| AWS ECS Fargate | Container execution |
| AWS ALB | Incoming traffic distribution |
| Terraform | Infrastructure provisioning |
| GitHub Actions | CI/CD automation |
| CloudWatch | Logs and monitoring |

## Technology Stack

**Backend**
- Java 21
- Spring Boot
- Node.js
- NestJS
- PostgreSQL

**Cloud & DevOps**
- AWS (EC2, ECR, ECS, EKS, SQS, RDS, IAM, VPC, ALB)
- Docker
- Terraform
- GitHub Actions

**Testing**
- JUnit 5
- Mockito
- Jest
- k6

## Getting Started

### Prerequisites

- Java 21
- Node.js
- Docker and Docker Compose
- Git

For AWS deployment:
- AWS CLI
- Terraform
- Configured AWS credentials

### Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/cloud-order-platform.git

cd cloud-order-platform
```

### Configure Environment Variables

Create the required environment configuration files for each service.

Example:

```env
DATABASE_URL=postgresql://user:password@localhost:5432/orders
```

Never commit credentials or sensitive environment variables.

### Start Local Infrastructure

```bash
docker compose -f docker/docker-compose.yml up -d
```

Start the Order API and Notification Worker using their respective development commands.

See the individual service README files for application-specific instructions.

## API

The Order API exposes REST endpoints for order management.

Planned endpoint structure:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create an order |
| GET | `/api/orders` | List orders |
| GET | `/api/orders/{id}` | Retrieve an order |
| PUT | `/api/orders/{id}/status` | Update order status |

API documentation will be available through OpenAPI/Swagger once implemented.

## Testing

Run tests from the respective service directories.

**Spring Boot**

```bash
./gradlew test
```

**NestJS**

```bash
npm test
```

**Performance Testing**

```bash
k6 run performance/k6/orders.js
```

Performance tests will evaluate throughput, response times, latency percentiles, and error rates.

## Infrastructure & Deployment

AWS infrastructure is provisioned using Terraform.

The target deployment architecture includes:

- VPC and networking configuration.
- ECR repositories for Docker images.
- ECS Fargate services.
- Application Load Balancer.
- RDS PostgreSQL.
- SQS and Dead Letter Queue.
- IAM roles and policies.
- CloudWatch monitoring.

Deployment instructions and infrastructure configuration are maintained in `docs/DEPLOYMENT.md`.

## CI/CD

GitHub Actions automates the application delivery process:

1. Source code validation.
2. Application build.
3. Unit and integration tests.
4. Docker image creation.
5. Image publishing to Amazon ECR.
6. Deployment to Amazon ECS.
7. Post-deployment health checks.

## Project Status

**Status:** In Development

The project is being implemented incrementally, starting with local development and progressing toward a fully automated AWS deployment.

Features, architecture diagrams, and deployment instructions will be updated as implementation progresses.

---

**Author:** YOUR NAME

**Repository:** [cloud-order-platform](https://github.com/YOUR_USERNAME/cloud-order-platform)

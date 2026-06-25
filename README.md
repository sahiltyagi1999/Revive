# Refurbished Laptop E-Commerce Backend

Backend-only microservice system for a refurbished laptop store. The repository keeps each service isolated so teams can build, deploy, scale, and reason about them independently.

## Services

| Folder | Stack | Storage | Responsibility |
| --- | --- | --- | --- |
| `services/auth-service` | Spring Boot | PostgreSQL | Signup, login, JWT issuing, user profile. |
| `services/product-service` | Spring Boot | MongoDB | Refurbished laptop catalog and inventory metadata. |
| `services/cart-service` | Spring Boot, gRPC | Redis | Fast temporary carts before checkout; exposes gRPC for order-service. |
| `services/order-service` | Spring Boot, gRPC client | PostgreSQL, Kafka | Converts carts into durable orders and calls cart/payment over gRPC. |
| `services/payments-service` | Go, Gin, gRPC | PostgreSQL, Kafka | Razorpay order creation and payment verification over internal gRPC, REST for direct testing/webhooks. |
| `services/notification-service` | Node.js, Express | Kafka | Consumes payment events and sends Gmail notifications. |

## Main Flow

1. User signs up or logs in through `auth-service`.
2. User browses refurbished laptops from `product-service`.
3. Cart items live in Redis through `cart-service`.
4. Checkout calls `order-service`.
5. `order-service` reads and clears the Redis cart by calling `cart-service` over gRPC, saves the order in PostgreSQL, and calls the Go payment service over gRPC.
6. Payment verification updates payment state and publishes Kafka events.
7. `notification-service` consumes Kafka events and sends email through Gmail SMTP.

## Run Locally

Copy `.env.example` to `.env` and fill secrets. Then:

```bash
docker compose up --build
```

Useful service URLs:

- Auth: `http://localhost:8081`
- Products: `http://localhost:8082`
- Cart: `http://localhost:8083`
- Orders: `http://localhost:8084`
- Payments: `http://localhost:8085`
- Notifications health: `http://localhost:8090/health`
- Cart gRPC: `localhost:9093`
- Payment gRPC: `localhost:9095`

In cloud deployment, replace these localhost URLs with each service's hosted URL or internal cloud DNS name, for example `https://auth.api.example.com` or `http://cart-service.namespace.svc.cluster.local`.

## Architecture Notes

- PostgreSQL is used for users, orders, and payments because these need strong consistency and transactional records.
- MongoDB is used for products because catalog documents evolve naturally with specs, grades, images, warranty metadata, and search filters.
- Redis is used for carts because carts are temporary, frequently mutated, and safe to rebuild before checkout.
- gRPC is used for internal service-to-service communication where low-overhead typed contracts matter: `order-service -> cart-service` and `order-service -> payments-service`.
- Kafka is used for notification delivery because emails should not block checkout or payment verification.
- Discovery service and API gateway are intentionally not included in this version. In a cloud-hosted deployment, each service can be exposed through fixed hosted URLs, private load balancer DNS, Kubernetes service DNS, or a managed cloud API gateway if needed.
- Service classes contain small comments where an OOP pattern or design pattern is intentionally used.

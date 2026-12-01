# E-Commerce App

A full-stack e-commerce application: a **Spring Boot** REST API and a **React** storefront.
Customers can browse and search products, fill a cart, save delivery addresses, place orders and
(mock) pay for them. Admins manage products, categories and order fulfilment.

> Built as a learning project. Payments are simulated: no real card data is processed or stored.

## Features

**Storefront**
- Product list with keyword search (name or category), category filter, price range and pagination
- Product photos (by image URL)
- Cart with automatic server-side price calculation
- Multiple delivery addresses per user
- Checkout with stock check, order history, pay later, cancel

**Admin**
- Create, edit and delete products and categories
- See all orders and move them through `PAID → SHIPPED → DELIVERED`

**Backend**
- JWT authentication, BCrypt password hashing, role-based access (`CUSTOMER`, `ADMIN`)
- The user is always taken from the token, never from the request body, so nobody can act on another user's cart or orders
- Stock is reduced on checkout and restored on cancellation, inside a transaction
- Unit price and delivery address are copied into the order, so later changes do not alter past orders
- Order status rules (e.g. a shipped order cannot be cancelled)
- Bean Validation with field-level error messages, central exception handling with proper HTTP status codes
- CORS configured for the React dev server

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17+, Spring Boot 3.3, Spring Security, Spring Data JPA, Hibernate |
| Mapping / boilerplate | MapStruct, Lombok |
| Auth | JWT (jjwt), BCrypt |
| Database | MySQL 8 (Docker) |
| Frontend | React 18, React Router, Vite |
| Tests | JUnit 5, Mockito |

## Project structure

```
ecommerce-app/
├── backend/     Spring Boot API (controller → service → repository, DTOs, mappers)
├── frontend/    React app (Vite)
└── docs/        Screenshots
```

## Screenshots

| Products | Cart & checkout |
|---|---|
| ![Products](docs/screenshots/products.png) | ![Checkout](docs/screenshots/checkout.png) |

| Orders | Admin panel |
|---|---|
| ![Orders](docs/screenshots/orders.png) | ![Admin](docs/screenshots/admin.png) |

## How to run

You need: **Docker Desktop**, **JDK 17+**, **Node.js 18+**.
Start the three parts in this order, each in its own terminal.

### 1. Database (MySQL in Docker)

```bash
docker run --name ecommerce-mysql \
  -e MYSQL_ROOT_PASSWORD=change_me \
  -e MYSQL_DATABASE=app \
  -p 3307:3306 -d mysql:8
```

Next time just start the existing container: `docker start ecommerce-mysql`.

### 2. Backend (http://localhost:8080)

The backend reads two secrets from environment variables, so nothing sensitive lives in the repo.

Generate a JWT secret (PowerShell):

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
```

Linux / macOS: `openssl rand -base64 32`

Run:

```powershell
cd backend
$env:DB_PASSWORD="change_me"
$env:JWT_SECRET="<the generated value>"
.\mvnw spring-boot:run
```

(Linux / macOS: `export DB_PASSWORD=... JWT_SECRET=...` and `./mvnw spring-boot:run`.)
In IntelliJ you can set the same two variables under *Run → Edit Configurations → Environment variables*.

Tables are created automatically on first start (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Frontend (http://localhost:5173)

```bash
cd frontend
npm install
npm run dev
```

The API address is set in `frontend/.env` (`VITE_API_URL=http://localhost:8080`).

### 4. Create an admin user

New accounts are always `CUSTOMER`. Register one in the UI, then promote it:

```bash
docker exec -it ecommerce-mysql mysql -uroot -pchange_me app \
  -e "UPDATE users SET role='ADMIN' WHERE email='you@example.com';"
```

Log in again and an **Admin** link appears in the header.

### Demo card numbers

The payment is a simulation. Any 16-digit number is accepted, except numbers ending in `0000`, which are declined (to test the failure flow).

## API overview

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/users` | Public (register) |
| POST | `/api/auth/login` | Public |
| GET | `/api/products?keyword=&categoryId=&minPrice=&maxPrice=&page=&size=` | Public |
| GET | `/api/categories` | Public |
| POST / PUT / DELETE | `/api/products`, `/api/products/{id}`, `/api/categories` | Admin |
| GET / POST | `/carts/me`, `/carts/add` | Logged in |
| DELETE | `/carts/remove/{productId}` | Logged in |
| GET / POST / DELETE | `/api/addresses` | Logged in |
| POST | `/orders/checkout` | Logged in |
| GET | `/orders/me` | Logged in |
| POST | `/orders/{id}/pay` | Logged in (own orders) |
| PUT | `/orders/{id}/cancel` | Logged in (own orders) |
| GET | `/api/admin/orders` | Admin |
| PUT | `/api/admin/orders/{id}/status` | Admin |

Send the token as `Authorization: Bearer <token>`.

## Order lifecycle

```
checkout → PENDING_PAYMENT → pay → PAID → SHIPPED → DELIVERED
                  │             │
                  └── cancel ───┴──► CANCELLED   (stock is restored)
```

## Tests

```bash
cd backend
./mvnw test
```

`OrderServiceTest` covers checkout rules with Mockito (empty cart). The default `AppApplicationTests`
loads the full Spring context, so it needs the database and the two environment variables above.

## Possible next steps

- Product image upload instead of image URLs
- Cart quantity update and "clear cart"
- Optimistic locking (`@Version`) for concurrent stock updates
- Real payment provider integration
- Swagger / OpenAPI documentation
- Run backend and frontend with `docker compose`

## License

MIT

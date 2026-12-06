# Stockroom

Stockroom is a Java inventory and reservation app with a responsive browser-based operations dashboard.

## What it does

- Track products, SKUs, categories, storage locations, unit prices, and reorder points.
- Reserve available units against an order reference without deducting physical stock.
- Fulfill reservations (deducting stock) or release them (making units available again).
- Adjust stock while preventing changes that would leave fewer on-hand units than active reservations.
- View live stock, low-stock alerts, recent reservations, and searchable/filterable tables.

## Requirements

- Java 17 or newer
- Maven 3.6 or newer

## Run locally

```powershell
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The sample catalog is created on first run. Inventory is stored in the local `data/stockroom` H2 database and remains available across restarts.

Build and run the test suite with:

```powershell
mvn test
```

## API

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/dashboard` | Inventory and reservation summary |
| `GET` | `/api/products` | List products with on-hand, reserved, and available stock |
| `POST` | `/api/products` | Add a product |
| `POST` | `/api/products/{id}/stock-adjustments` | Add or remove physical stock |
| `GET` | `/api/reservations` | List reservations, newest first |
| `POST` | `/api/reservations` | Reserve available units |
| `PATCH` | `/api/reservations/{id}` | Set an active reservation to `FULFILLED` or `RELEASED` |

The H2 browser console is available at `/h2-console` during local development (JDBC URL `jdbc:h2:file:./data/stockroom`, user `sa`, blank password).

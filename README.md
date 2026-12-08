# Автосервис

ДЗ: Spring Boot + JPA + PostgreSQL (+ Redis в ДЗ 2). Тема №9.

**Связи:** Owner 1:N Car, Car 1:1 InsurancePolicy, Car N:M Service через WorkOrder.

## Запуск

```bash
docker compose up -d
./mvnw spring-boot:run
```

БД: `localhost:5437`, Redis: `localhost:6380`, API: `http://localhost:8090`.

Postman: импорт `postman/Autoservice.postman_collection.json`.

## Примеры запросов

```bash
# владелец
curl -X POST http://localhost:8090/api/owners -H 'Content-Type: application/json' \
  -d '{"fullName":"Петров","phone":"+79007654321","email":"p@mail.ru"}'

# машина
curl -X POST http://localhost:8090/api/cars -H 'Content-Type: application/json' \
  -d '{"vin":"XTA210990Y7654321","brand":"Toyota","model":"Camry","year":2020,"licensePlate":"B456CD777","ownerId":1}'

# полис
curl -X POST http://localhost:8090/api/insurance-policies -H 'Content-Type: application/json' \
  -d '{"policyNumber":"OSAGO-1","insurer":"РЕСО","validFrom":"2026-01-01","validTo":"2026-12-31","coverageAmount":500000,"carId":1}'

# услуга
curl -X POST http://localhost:8090/api/services -H 'Content-Type: application/json' \
  -d '{"code":"TIRE","name":"Шиномонтаж","description":"замена","basePrice":4000}'

# заказ-наряд
curl -X POST http://localhost:8090/api/work-orders -H 'Content-Type: application/json' \
  -d '{"orderDate":"2026-11-24","cost":4000,"status":"NEW","comment":"тест","carId":1,"serviceItemId":1}'

curl 'http://localhost:8090/api/work-orders/by-status?status=IN_PROGRESS'
curl 'http://localhost:8090/api/work-orders/by-vin?vin=XTA210990Y1234567'
curl 'http://localhost:8090/api/work-orders/search?status=DONE&minCost=3000'
curl 'http://localhost:8090/api/insurance-policies/by-license-plate?licensePlate=A123BC777'
```

## ДЗ 2 (Redis)

| Пункт | Класс/метод |
|-------|-------------|
| 1. Redis | `docker-compose.yml`, `application.yml` |
| 2. Кэш | `ServiceItemServiceImpl.getById` / `update` |
| 3. Лимит | `RateLimiter`, `WorkOrderServiceImpl.create` |
| 4. Рейтинг | `ServiceRatingService`, `/api/rating/services` |

```bash
# кэш (1-й раз в логе cache miss + SELECT, 2-й — нет)
curl http://localhost:8090/api/services/1
curl http://localhost:8090/api/services/1
docker exec -it autoservice-redis redis-cli TTL cache:services::1

# лимит (4-й раз → 429)
curl -X POST http://localhost:8090/api/work-orders -H 'Content-Type: application/json' \
  -d '{"orderDate":"2026-12-07","cost":1000,"status":"NEW","comment":"x","carId":1,"serviceItemId":1}'

# рейтинг
curl 'http://localhost:8090/api/rating/services/top?limit=5'
curl http://localhost:8090/api/rating/services/1
docker exec -it autoservice-redis redis-cli ZREVRANGE rating:service:cost 0 4 WITHSCORES
```

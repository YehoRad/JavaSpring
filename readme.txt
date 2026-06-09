
http://localhost:8080/ — головна сторінка
http://localhost:8080/h2-console — консоль бази даних (пароль не потрібний)

http://localhost:8080/swagger-ui/index.html — CRUD-операції:

* `GET /api/news` — Отримати всі наявні новини міських служб. 
* `POST /api/news/critical` — Опублікувати новину. 
* `POST /api/news/sync` — Примусове оновлення новин. 
* `PUT /api/news/{id}` — Редагувати новину. 
* `DELETE /api/news/{id}` — Примусово видалити новину.

# Отчет по лабораторной работе №5
**Тема:** Клиент-серверное взаимодействие. Разработка десктопного клиента на Java Swing (система «Торговля ценными бумагами»)

**Выполнил:** Алматов С.А.  
**Группа / Номер зачетной книжки:** 12002408  
**Направление:** 09.03.02 Информационные системы и технологии  

---

## 1. Цель работы
Получить практические навыки работы с Spring Framework и построить клиент-серверную систему, разработав кросс-платформенное десктопное клиентское приложение на Java Swing, взаимодействующее с серверным REST API по протоколу HTTP.

## 2. Задание
1. Изучить теоретический материал по клиент-серверной архитектуре и протоколам взаимодействия.
2. Доработать серверное Spring Boot приложение для предоставления данных из базы PostgreSQL через REST API.
3. Разработать десктопное клиентское приложение на Java Swing с формой авторизации и основным окном просмотра заявок.
4. Выполнить дополнительные задания: вывод расширенных данных из БД, добавление и удаление заявок с проверкой ролей, сортировка и улучшение пользовательского интерфейса.
5. Протестировать совместную работу сервера, веб-интерфейса, десктопного клиента и БД, оформить отчет.

## 3. Выполнение базовой части
Клиент-серверная архитектура разделяет программный комплекс на два взаимодействующих по сети модуля:
* **Серверная часть (`demo`, Spring Boot + PostgreSQL)** — обрабатывает HTTP-запросы, выполняет аутентификацию и проверку ролей в Spring Security, реализует бизнес-логику и сохраняет данные в реляционной БД `trading_db`.
* **Клиентская часть (`client/`, Java Swing)** — автономное десктопное графическое приложение, отправляющее HTTP-запросы к серверу с заголовком `Authorization: Basic` (логин и пароль в кодировке Base64) и отображающее полученный JSON-ответ пользователю.

Для реализации взаимодействия выполнены следующие шаги:
1. В серверном проекте создан REST-контроллер **`OrderApiController`** (`/api/orders`), возвращающий список торговых заявок из PostgreSQL в формате JSON (`ResponseEntity<List<TradeOrder>>`).
2. В конфигурации безопасности **`SecurityConfig`** включена поддержка **HTTP Basic** (`httpBasic(Customizer.withDefaults())`) и отключена проверка браузерного CSRF-токена для маршрутов `/api/**`.
3. Разработан отдельный клиентский модуль на базе стандартной библиотеки **Java Swing** и `java.net.HttpURLConnection`, состоящий из двух классов:
   * **`LoginForm`** — окно аутентификации с полями ввода логина и пароля (`JPasswordField`), кодированием учетных данных в Base64 и проверкой доступа через `GET http://localhost:8080/api/orders`;
   * **`TradingClientForm`** — главное окно терминала с загрузкой списка заявок, ручным парсингом JSON-ответа (`parseJson`, `extractField`) и кнопкой обновления данных.

### Спецификация REST API для клиентского приложения
| Метод и URL | Роли доступа (`@PreAuthorize`) | Назначение |
| :--- | :--- | :--- |
| `GET /api/orders?sort=...` | `CLIENT`, `ANALYST`, `ADMIN` | Получение списка всех заявок из PostgreSQL с сортировкой |
| `POST /api/orders` | `CLIENT`, `ADMIN` | Создание новой торговой заявки и сохранение в БД |
| `PUT /api/orders/{id}/status` | `ADMIN` | Изменение статуса исполнения заявки с записью в `order_history` |
| `DELETE /api/orders/{id}` | `ADMIN` | Удаление торговой заявки из БД по идентификатору |

## 4. Выполнение дополнительных заданий
В рамках дополнительного задания функционал клиентского и серверного приложений был расширен по всем пунктам:
1. **Вывод дополнительных данных из БД:** вместо простого списка `JList` использована таблица `JTable`, отображающая все ключевые поля из PostgreSQL: `ID`, тикер, операцию, категорию, количество лотов, цену, расчетную сумму, приоритет, срок действия, статус исполнения и комментарий.
2. **Удаление заявок по ролям:** реализована кнопка «Удалить (ADMIN)», отправляющая `DELETE /api/orders/{id}`. На сервере метод защищен аннотацией `@PreAuthorize("hasRole('ADMIN')")`; при попытке удаления под ролью `CLIENT` или `ANALYST` сервер возвращает код `403 Forbidden`, а клиент выводит диалоговое предупреждение.
3. **Добавление заявок из клиента:** в нижней части окна добавлена форма создания новой торговой заявки (`POST /api/orders` с JSON-телом в кодировке UTF-8), доступная ролям `CLIENT` и `ADMIN`.
4. **Сортировка заявок:** добавлен выпадающий список (`JComboBox`), позволяющий сортировать записи по `id`, тикеру (`ticker`), цене (`price`) и итоговой сумме (`total`) через параметр запроса `?sort=...`.
5. **Улучшение пользовательского интерфейса:** применена встроенная тема оформления `NimbusLookAndFeel`, структурированная компоновка (`BorderLayout` + сгруппированные верхняя и нижняя панели), табличное представление с прокруткой (`JScrollPane`), смена пользователя без перезапуска программы и информативные диалоговые окна `JOptionPane`.

## 5. Результаты тестирования
Тестирование выполнялось при одновременно запущенном сервере Spring Boot (`http://localhost:8080`) и десктопном клиенте `LoginForm`:

1. **Авторизация в десктопном клиенте:** выполнен запуск `LoginForm` и ввод учетных данных `client` / `password`. После успешного ответа `200 OK` от `/api/orders` открылось главное окно терминала.

     <img width="325" height="164" alt="image" src="https://github.com/user-attachments/assets/16135219-ca29-4dec-a6c8-3a30372afc4b" />


2. **Просмотр, добавление заявки и синхронизация с веб-терминалом:** под ролью `CLIENT` через форму десктопного клиента добавлена новая заявка `YDEX`. Заявка отобразилась в таблице `JTable`, а после обновления страницы `http://localhost:8080/` появилась и в браузере (подтверждена единая БД PostgreSQL).

   <img width="1237" height="933" alt="image" src="https://github.com/user-attachments/assets/f0a54c51-c85c-4728-8dcd-4b75fbde2927" />


3. **Проверка ограничения прав доступа:** при попытке удалить заявку под учетной записью `client` сервер вернул код `403 Forbidden`, а клиент вывел сообщение об отсутствии прав.

   <img width="1209" height="348" alt="image" src="https://github.com/user-attachments/assets/0a79e09c-3a34-49d3-afdc-abf6a2ae43a7" />


4. **Работа под ролью `ADMIN` (сортировка, смена статуса и удаление):** выполнен повторный вход под `admin` / `password`, проверена сортировка заявок по сумме/цене, изменен статус заявки `YDEX` на «Исполнена», а затем выполнено ее удаление из базы данных.

   <img width="1030" height="509" alt="image" src="https://github.com/user-attachments/assets/c4890f60-7786-4426-9a8c-85ecbfcc98f8" />
   <img width="1026" height="508" alt="image" src="https://github.com/user-attachments/assets/2aea9836-3848-4c72-9f26-d3e563b16732" />


## 6. Исходный код ключевых компонентов

### Серверный REST-контроллер (`OrderApiController.java`)
```java
package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {
    private final TradeOrderService orderService;

    public OrderApiController(TradeOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'ANALYST', 'ADMIN')")
    public ResponseEntity<List<TradeOrder>> getAllOrders(
            @RequestParam(required = false, defaultValue = "id") String sort) {
        return ResponseEntity.ok(orderService.getAllSorted(sort));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public ResponseEntity<TradeOrder> createOrder(@RequestBody TradeOrder order, Authentication auth) {
        return ResponseEntity.ok(orderService.addOrder(order, auth.getName()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TradeOrder> updateStatus(@PathVariable Long id,
                                                   @RequestParam boolean executed,
                                                   Authentication auth) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, executed, auth.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}

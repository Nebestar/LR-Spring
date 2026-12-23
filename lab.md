# Отчет по лабораторной работе №4
**Тема:** Взаимодействие Spring Boot и PostgreSQL (система «Торговля ценными бумагами»)

**Выполнил:** Алматов С.А.  
**Группа / Номер зачетной книжки:** 12002408  
**Направление:** 09.03.02 Информационные системы и технологии  

---

## 1. Цель работы
Получить практические навыки работы с Spring Framework, модулем Spring Data JPA (Hibernate ORM) и реляционной СУБД PostgreSQL для организации долговременного хранения данных кросс-платформенного веб-приложения.

## 2. Задание
1. Изучить теоретический материал по взаимодействию Spring Boot и PostgreSQL.
2. Создать базу данных в СУБД PostgreSQL и перевести веб-приложение «Торговля ценными бумагами» на хранение данных в БД.
3. Выполнить дополнительные задания по расширению схемы базы данных.
4. Проверить сохранение данных в pgAdmin 4 и оформить отчет.

## 3. Выполнение базовой части
Для взаимодействия приложения на базе Spring Boot с реляционной СУБД используется спецификация **JPA (Java Persistence API)**, ORM-библиотека **Hibernate** (преобразует Java-объекты в записи таблиц БД и обратно) и модуль **Spring Data JPA**, позволяющий выполнять CRUD-операции через интерфейсы `JpaRepository` без написания шаблонного SQL-кода.

В ходе работы выполнены следующие шаги:
1. В СУБД **PostgreSQL 16** через инструмент администрирования **pgAdmin 4** создана база данных `trading_db`.
2. В файл `pom.xml` добавлены зависимости `spring-boot-starter-data-jpa` и JDBC-драйвер `org.postgresql:postgresql` (`<scope>runtime</scope>`).
3. В файле `src/main/resources/application.properties` настроено подключение к базе данных (`jdbc:postgresql://localhost:5432/trading_db`), включено автоматическое создание и обновление таблиц (`spring.jpa.hibernate.ddl-auto=update`) и вывод SQL-запросов в консоль (`spring.jpa.show-sql=true`).
4. Класс модели `TradeOrder` преобразован в JPA-сущность с помощью аннотаций `@Entity`, `@Table(name = "trade_orders")`, `@Id` и `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
5. Временное хранилище в памяти (`ArrayList`) заменено интерфейсом `TradeOrderRepository extends JpaRepository<TradeOrder, Long>`, в котором также реализован параметризованный JPQL-запрос (`@Query`) для безопасного поиска и фильтрации заявок по тикеру, комментарию и категории.

### Конфигурация подключения (`application.properties`)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/trading_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## 4. Выполнение дополнительных заданий
В рамках дополнительного задания схема базы данных `trading_db` была расширена до пяти связанных таблиц:

1. **Модернизация основной таблицы (`trade_orders`):** добавлены поля даты и времени создания (`created_at`), приоритета заявки (`priority`) и категории финансового инструмента (`category`).
2. **Таблица этапов исполнения (`order_executions`, аналог `SubTask`):** хранит `id`, описание этапа (`description`), статус выполнения (`completed`) и внешний ключ `order_id`. Реализована связь «один ко многим» (`@OneToMany` / `@ManyToOne`) с таблицей `trade_orders`.
3. **Таблица пользователей (`app_users`, аналог `User`):** хранит `id`, имя пользователя (`username`), `email`, хеш пароля (`password`, алгоритм BCrypt) и роль (`CLIENT`, `ANALYST`, `ADMIN`). Реализован сервис `CustomUserDetailsService` для аутентификации Spring Security напрямую из PostgreSQL и связь `trade_orders.user_id → app_users.id`.
4. **Таблица истории входов (`login_history`):** с помощью слушателя событий `LoginAuditListener` (`AuthenticationSuccessEvent`) при каждом успешном входе в систему автоматически фиксируются ID пользователя, дата/время входа и IP-адрес.
5. **Таблица аудита изменений (`order_history`, аналог `TaskHistory`):** при смене статуса заявки в сервисном методе `TradeOrderService.updateOrderStatus()` (аннотация `@Transactional`) в рамках одной транзакции обновляется заявка и сохраняется запись с датой изменения, старым и новым статусом, логином исполнителя и `order_id`.

### Сводная структура таблиц БД `trading_db`
| Таблица (Сущность) | Ключевые поля | Назначение и связи |
| :--- | :--- | :--- |
| `app_users` (`AppUser`) | `id` (PK), `username` (UQ), `email`, `password`, `role` | Учетные записи пользователей с BCrypt-хешами паролей |
| `trade_orders` (`TradeOrder`) | `id` (PK), `user_id` (FK), `ticker`, `operation_type`, `category`, `quantity`, `price`, `priority`, `created_at`, `expiration_date`, `comment`, `executed` | Основная таблица торговых заявок; связь `N:1` с `app_users` |
| `order_executions` (`OrderExecution`) | `id` (PK), `order_id` (FK), `description`, `completed` | Этапы частичного исполнения заявки; связь `N:1` с `trade_orders` |
| `order_history` (`OrderHistory`) | `id` (PK), `order_id` (FK), `changed_at`, `old_status`, `new_status`, `changed_by` | История смены статусов заявок; связь `N:1` с `trade_orders` |
| `login_history` (`LoginHistory`) | `id` (PK), `user_id` (FK), `login_time`, `ip_address` | Журнал успешных входов пользователей; связь `N:1` с `app_users` |

## 5. Результаты тестирования
Тестирование проводилось в IntelliJ IDEA, веб-браузере (`http://localhost:8080/`) и утилите администрирования **pgAdmin 4**:

1. **Автоматическое создание таблиц и инициализация БД:** при первом запуске `DemoApplication` Hibernate автоматически сгенерировал все 5 таблиц в базе `trading_db`, а компонент `DataInitializer` создал учетные записи (`client`, `analyst`, `admin`) с BCrypt-хешами и две стартовые заявки (`SBER` и `OFZ-26238`).
   <img width="1837" height="616" alt="image" src="https://github.com/user-attachments/assets/7e824088-8a9c-4a65-920c-df49a6ee1795" />


2. **Работа в веб-терминале и проверка сохранности данных:** под ролью `CLIENT` добавлена новая торговая заявка `GAZP`, под ролью `ADMIN` ее статус изменен на «Исполнена». После полной остановки и повторного запуска сервера Spring Boot все данные сохранились.
<img width="1002" height="910" alt="image" src="https://github.com/user-attachments/assets/737cd95e-2685-4076-9d60-7525efa07b58" />

3. **Проверка данных в pgAdmin 4:** в дереве объектов базы `trading_db` подтверждено наличие всех 5 таблиц (`app_users`, `login_history`, `order_executions`, `order_history`, `trade_orders`), а также выполнены SQL-запросы для проверки сохраненных записей и связей:
   ```sql
   SELECT id, ticker, operation_type, category, quantity, price, priority, executed, user_id
   FROM public.trade_orders
   ORDER BY id ASC;
   <img width="1598" height="758" alt="image" src="https://github.com/user-attachments/assets/1c1eea66-88b6-4807-9da0-150310c9af3c" />
<img width="1012" height="255" alt="image" src="https://github.com/user-attachments/assets/08e4316b-7ea9-4c4a-ba4e-a06eec0c759d" />
<img width="1003" height="311" alt="image" src="https://github.com/user-attachments/assets/055760f2-16ff-4cd6-998d-cfbb94303c59" />
<img width="782" height="364" alt="image" src="https://github.com/user-attachments/assets/ca459e06-e992-4ad5-8548-0806abe6b5e8" />


## 6. Исходный код ключевых компонентов

### JPA-сущность торговой заявки (`TradeOrder.java`, фрагмент)
```java
@Entity
@Table(name = "trade_orders")
public class TradeOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String ticker;

    @Column(name = "operation_type", nullable = false, length = 20)
    private String operationType;

    @Column(nullable = false, length = 30)
    private String category;

    private int quantity;
    private double price;
    private String priority = "Обычный";
    private LocalDateTime createdAt = LocalDateTime.now();
    private String expirationDate;
    private String comment;
    private boolean executed = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private List<OrderExecution> executions = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OrderHistory> history = new ArrayList<>();
}
```

### Репозиторий заявок (`TradeOrderRepository.java`)
```java
package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {
    @Query("SELECT o FROM TradeOrder o WHERE " +
           "(:keyword = '' OR LOWER(o.ticker) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(COALESCE(o.comment, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category = 'Все' OR o.category = :category) " +
           "ORDER BY o.id ASC")
    List<TradeOrder> searchOrders(@Param("keyword") String keyword, @Param("category") String category);
}
```

## 7. Вывод
В ходе лабораторной работы веб-приложение «Торговля ценными бумагами» было успешно переведено на реляционную СУБД PostgreSQL с использованием Spring Data JPA и Hibernate ORM. Реализована схема из пяти связанных таблиц (`app_users`, `trade_orders`, `order_executions`, `order_history`, `login_history`), настроена аутентификация Spring Security из базы данных, транзакционное обновление статусов с аудитом и автоматическая регистрация входов пользователей.

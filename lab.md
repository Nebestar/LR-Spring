# Отчет по лабораторной работе №6

**Тема:** Разработка мобильного клиента под Android (система «Торговля ценными бумагами»)

**Выполнил:** Алматов С.А.

**Группа:** 12002408

**Направление:** 09.03.02 Информационные системы и технологии

## 1. Цель работы

Получить практические навыки работы с Spring Framework и разработать мобильное клиентское приложение под операционную систему Android, взаимодействующее с серверным REST API по протоколу HTTP.

## 2. Задание

1. Изучить теоретический материал по особенностям разработки клиентских приложений под Android и их отличиям от десктопных приложений на Java Swing.

2. Настроить Android-проект и виртуальное устройство (эмулятор) в среде разработки IntelliJ IDEA.

3. Разработать мобильный клиент для системы «Торговля ценными бумагами» с экраном аутентификации и отображением списка торговых заявок из БД PostgreSQL через REST API сервера Spring Boot.

4. Протестировать совместную работу сервера и Android-клиента на эмуляторе, оформить отчет.

## 3. Архитектура мобильного клиента и настройка проекта

В отличие от десктопного клиента на Java Swing, где интерфейс строится непосредственно в Java-коде, в Android разметка экранов описывается в XML-файлах (`res/layout`), жизненный цикл экранов управляется системой через классы `Activity` (`onCreate()`), а сетевые запросы выполняются асинхронно вне главного UI-потока.

В ходе работы был создан проект **`TradingAndroidClient`** (пакет `com.example.tradingandroid`) и выполнены следующие настройки:

1. **Подключение зависимостей (`app/build.gradle.kts`):** добавлены библиотеки:

   * `com.squareup.retrofit2:retrofit:2.9.0` — клиент для асинхронных HTTP-запросов к REST API;

   * `com.squareup.retrofit2:converter-gson:2.9.0` — автоматическая десериализация JSON-ответов сервера в Java-объекты;

   * `androidx.recyclerview:recyclerview:1.3.2` — компонент для прокручиваемого списка заявок;

   * `androidx.appcompat:appcompat:1.7.0` и `com.google.android.material:material:1.12.0` — поддержка `AppCompatActivity` и компонентов интерфейса.

2. **Конфигурация сетевой безопасности (`res/xml/network_security_config.xml`):** разрешен локальный HTTP-трафик (`cleartextTrafficPermitted="true"`) для специального IP-адреса **`10.0.2.2`**, который внутри Android-эмулятора перенаправляет запросы на `localhost` хост-компьютера с сервером Spring Boot.

3. **Манифест приложения (`AndroidManifest.xml`):** добавлено разрешение `<uses-permission android:name="android.permission.INTERNET" />`, подключен файл `network_security_config`, задана тема `Theme.AppCompat.Light.DarkActionBar` и зарегистрированы две активности — стартовая `LoginActivity` и экран списка `OrderListActivity`.

### Структура компонентов приложения

| Файл | Назначение |
| ----- | ----- |
| `activity_login.xml` | XML-разметка экрана входа (поля логина/пароля и кнопка «Войти») |
| `activity_orders.xml` | XML-разметка главного экрана (кнопка обновления и `RecyclerView`) |
| `item_order.xml` | XML-шаблон одного элемента списка торговых заявок |
| `TradeOrder.java` | Модель данных заявки, поля которой соответствуют JSON-ответу сервера |
| `OrderApi.java` | Интерфейс Retrofit с описанием запроса `@GET("/api/orders")` и заголовка `Authorization` |
| `OrderAdapter.java` | Адаптер `RecyclerView` и `OrderViewHolder` для привязки данных заявки к элементам списка |
| `LoginActivity.java` | Экран аутентификации: кодирование `логин:пароль` в Base64 и передача токена через `Intent` |
| `OrderListActivity.java` | Выполнение асинхронного запроса к `http://10.0.2.2:8080/api/orders`, обработка `401` и вывод списка |

### Сетевая конфигурация (`network_security_config.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">10.0.2.2</domain>
    </domain-config>
</network-security-config>
```

## 4. Результаты тестирования

Тестирование проводилось при запущенном сервере Spring Boot (`http://localhost:8080`, БД PostgreSQL `trading_db`) и виртуальном устройстве **Pixel 7 (Android API 37.2)** в IntelliJ IDEA:

1. **Структура проекта `TradingAndroidClient`:** подтверждено наличие всех Java-классов, XML-макетов, манифеста и сетевой конфигурации.

   <img width="450" height="631" alt="image" src="https://github.com/user-attachments/assets/460421be-4d4c-4a05-b48f-17039603c4db" />


2. **Экран авторизации (`LoginActivity`):** приложение успешно собрано Gradle и запущено на эмуляторе Pixel 7; отображается форма входа с маскировкой пароля.

   <img width="295" height="642" alt="image" src="https://github.com/user-attachments/assets/1b930532-da54-4409-8044-a70821538231" />


3. **Получение данных из PostgreSQL через REST API (`OrderListActivity`):** после входа под `client` / `password` Retrofit выполнил запрос `GET http://10.0.2.2:8080/api/orders` с заголовком `Authorization: Basic ...`, Gson преобразовал JSON в `List<TradeOrder>`, и `RecyclerView` отобразил все заявки из базы данных.

   <img width="482" height="516" alt="image" src="https://github.com/user-attachments/assets/5988fade-26ee-48fa-82c2-6bfe2b114254" />


4. **Проверка синхронизации с веб-терминалом:** в браузере (`http://localhost:8080/`) добавлена новая торговая заявка `LKOH`, после чего по нажатию кнопки «Обновить список заявок» в Android-приложении новая запись сразу отобразилась в списке эмулятора.

   <img width="1709" height="850" alt="image" src="https://github.com/user-attachments/assets/5991d57f-1b4e-4643-8fcc-d4d43a24e194" />


## 5. Исходный код ключевых компонентов

### Интерфейс Retrofit (`OrderApi.java`)

```java
package com.example.tradingandroid;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface OrderApi {
    @GET("/api/orders")
    Call<List<TradeOrder>> getOrders(@Header("Authorization") String authHeader);
}
```

### Экран входа (`LoginActivity.java`, фрагмент)

```java
loginButton.setOnClickListener(v -> {
    String username = usernameField.getText().toString().trim();
    String password = passwordField.getText().toString();

    if (username.isEmpty() || password.isEmpty()) {
        Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show();
        return;
    }

    String encodedAuth = Base64.encodeToString(
            (username + ":" + password).getBytes(), Base64.NO_WRAP);

    Intent intent = new Intent(LoginActivity.this, OrderListActivity.class);
    intent.putExtra("authHeader", encodedAuth);
    startActivity(intent);
});
```

### Загрузка заявок с сервера (`OrderListActivity.java`, фрагмент)

```java
private void loadOrders() {
    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    OrderApi orderApi = retrofit.create(OrderApi.class);
    Call<List<TradeOrder>> call = orderApi.getOrders("Basic " + authHeader);

    call.enqueue(new Callback<List<TradeOrder>>() {
        @Override
        public void onResponse(Call<List<TradeOrder>> call, Response<List<TradeOrder>> response) {
            if (response.isSuccessful() && response.body() != null) {
                OrderAdapter adapter = new OrderAdapter(response.body());
                recyclerView.setAdapter(adapter);
            } else if (response.code() == 401) {
                Toast.makeText(OrderListActivity.this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(OrderListActivity.this, "Ошибка сервера: " + response.code(), Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onFailure(Call<List<TradeOrder>> call, Throwable t) {
            Log.e("OrderListActivity", "Ошибка загрузки", t);
            Toast.makeText(OrderListActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
        }
    });
}
```

## 6. Вывод

В ходе лабораторной работы разработано мобильное клиентское приложение под Android для системы «Торговля ценными бумагами». Настроено взаимодействие эмулятора с сервером Spring Boot по адресу `10.0.2.2:8080` через Retrofit и Gson с HTTP Basic-аутентификацией, реализован вывод и обновление списка торговых заявок из БД PostgreSQL в `RecyclerView`.

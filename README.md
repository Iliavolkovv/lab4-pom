# Лабораторная № 4. Page Object Model для SauceDemo

[Последний успешный отчёт Allure](https://iliavolkovv.github.io/lab4-pom/) · [Запуски GitHub Actions](https://github.com/Iliavolkovv/lab4-pom/actions)

Проект объединяет сценарии лабораторных № 2 и № 3 на Java 17, TestNG и Selenium. Для запуска нужны JDK 17+, Chrome и интернет. Maven Wrapper загружает Maven, WebDriverManager подбирает драйвер. Учебные данные для входа указаны на сайте SauceDemo.

## Проверка

```sh
./mvnw clean checkstyle:check test
./report.sh
```

Откройте target/html/index.html. В Windows используйте mvnw.cmd и команду mvnw.cmd allure:serve. Для видимых окон добавьте -Dheaded=true. После клонирования локальный хук включается командой git config core.hooksPath .githooks.

| Команда | Что проверяется |
|---|---|
| ./mvnw clean test -Dgroups=smoke | Вход и добавление товара |
| ./mvnw clean test -Dgroups=api | Общая корзина через REST Assured и Selenium |
| ./mvnw clean test -Dgroups=mobile | Сенсорное нажатие, ширина экрана и корзина |
| ./mvnw clean test -Dgroups=proxy | Поиск после обновления DOM, отсутствие элемента и CacheLookup |
| ./mvnw clean test -Dgroups=devtools | Подмена цены в локальной учебной странице |
| ./mvnw clean test | Все 16 сценариев в четырёх потоках |

При push в main запускается полный набор. Другие ветки запускают smoke, при открытии PR в main работают smoke и regression. Pages получает успешные отчёты основной ветки. Вручную можно воспроизвести деморежимы fail и retry из работы № 3.

## Архитектура

Исходники находятся в src/test/java/lab. BaseTest управляет жизненным циклом драйвера. PageManager хранит кэш страниц в текущей браузерной сессии, при завершении теста кэш удаляется. Метод createInventory переопределён для мобильного профиля. Эмуляция использует метрики iPhone 12 (390 × 844, масштаб 3) и события TOUCH в Chrome.

BasePage инициализирует стандартную PageFactory. StorePage добавляет общий HeaderComponent для каталога, корзины и оформления. Item ищет кнопку внутри конкретной карточки. LoginPage разделяет отправку формы и ожидание успешного входа. За бизнес-проверки отвечает TestNG.

LazyPageFactory работает с одиночными полями WebElement с FindBy, делегирует вызовы через java.lang.reflect.Proxy и выполняет новый поиск при каждом действии. Поддержка списков и CacheLookup остаётся в стандартной фабрике. Сравнение реализовано в ProxyTest.

## Контракт корзины

IProductService реализуют InventoryPage и ProductAPIService. В задании не указан серверный API SauceDemo. Для эксперимента CartBridge открывает изолированный HTTP-сервис на 127.0.0.1 со случайным портом и префиксом. Он читает ключ cart-contents в localStorage текущей сессии и записывает его при POST. Цена берётся из контрольного каталога на шесть товаров. Путь к сервису передаётся в конструктор клиента.

| Запрос | Результат |
|---|---|
| GET /products/{name} | Контрольная цена в JSON |
| GET /cart | Массив названий из хранилища браузера |
| POST /cart с телом {"name":"Sauce Labs Bike Light"} | Обновление корзины и список товаров |

В IntegrationTest сначала проверяется пустая корзина. После клика через UI выполняется GET без дублирующего POST. Обратная проверка добавляет другой товар через POST и обновляет каталог для чтения нового состояния. Удаление первого товара через UI снова проверяется через GET. Это проверка интеграции с локальным адаптером. Она не доказывает корректность независимого серверного API магазина.

[Ревью исходного кода](REVIEW.md)

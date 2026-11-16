import Config.ConfigProvider;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static Config.ConfigProvider.CONFIG;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.restassured.RestAssured.given;

@Tag("UItestdz")
public class dz5Task2TestClass {

    private int good1Id;

    @BeforeAll
    static void setUpConfiguration() {
        ConfigProvider.logConfig();
    }

    @Step("Создание товара '{0}' с ценой {1} через API")
    public int addgoodapi(String name, double price) {
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = Allure.step("Отправить POST-запрос на добавление товара '" + name + "'", () ->
                given()
                        .baseUri(CONFIG.baseUrl())
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );

        Allure.step("Проверить, что код ответа при создании товара равен 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        return response.path("data.id");
    }

    @BeforeEach
    public void prepareData() {
        Allure.step("Подготовка тестовых данных через API", () -> {
            good1Id = addgoodapi(CONFIG.firstItemName(), CONFIG.firstItemPrice());
        });
        Allure.step("Открытие главной страницы магазина", () -> {
            Selenide.open(CONFIG.baseUrl());
        });
    }

    @AfterEach
    void deleteAndClose() {
        Allure.step("Удаление тестового товара через API (ID: " + good1Id + ")", () -> {
            given()
                    .baseUri(CONFIG.baseUrl())
                    .auth().basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                    .delete("/goods/" + good1Id);
        });
        Allure.step("Закрытие браузера", () -> {
            Selenide.closeWebDriver();
        });
    }

    @Test
    @DisplayName("Добавление нового товара администратором")
    void addgoodadmin() {
        Allure.step("Переход в панель администратора", () -> {
            $("a[href='/admin']").click();
        });
        Allure.step("Авторизация под учетной записью администратора", () -> {
            $("#username").sendKeys(CONFIG.adminLogin());
            $("#password").sendKeys(CONFIG.adminPassword());
            $(".primary").click();
        });
        Allure.step("Добавление нового товара 'newgood' с ценой 1337", () -> {
            $("input#n-name").sendKeys("newgood");
            $("input#n-price").sendKeys("1337");
            $("#add-btn").click();
        });
        Allure.step("Возврат на главную страницу магазина", () -> {
            $("div:nth-child(1) > a").click();
        });
        Allure.step("Проверка отображения нового товара на главной странице", () -> {
            $("[data-name='newgood']:not([class='btn'])")
                    .as("Новый товар не появился")
                    .shouldBe(visible);
        });
    }

    @Test
    @DisplayName("Добавление товара в корзину")
    void addtocart() {
        String id = Allure.step("Получение ID товара 'newgood'", () ->
                $("button[data-name='newgood']").getAttribute("data-id")
        );
        Allure.step("Добавление товара 'newgood' в корзину", () -> {
            $("button[data-name=\"newgood\"]").click();
        });
        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });
        Allure.step("Проверка наличия товара 'newgood' в корзине", () -> {
            $("#cart-item-" + id + "> div:nth-child(1) > b")
                    .as("Товар не появился в корзине")
                    .shouldHave(text("newgood"));
        });
    }

    @Test
    @DisplayName("Авторизация администратора с неверным паролем")
    void wrongcreds() {
        Allure.step("Переход в панель администратора", () -> {
            $("a[href='/admin']").click();
        });
        Allure.step("Ввод неверных учетных данных администратора", () -> {
            $("#username").sendKeys(CONFIG.adminLogin());
            $("#password").sendKeys("secret124");
            $(".primary").click();
        });
        Allure.step("Проверка сообщения об ошибке авторизации", () -> {
            $(".alert-danger")
                    .as("Приняты неверные учетные данные")
                    .shouldHave(text("Неверные учетные данные пользователя"));
        });
    }

    @Test
    @DisplayName("Сохранение товара в корзине после обновления страницы")
    void reloadcart() {
        String id = Allure.step("Получение ID товара 'good1'", () ->
                $("button[data-name='good1']").getAttribute("data-id")
        );
        Allure.step("Добавление товара 'good1' в корзину", () -> {
            $("button[data-name='good1']").click();
        });
        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });
        Allure.step("Обновление страницы", () -> {
            Selenide.refresh();
        });
        Allure.step("Проверка сохранения товара 'good1' в корзине после обновления", () -> {
            $("#cart-item-" + id + " > div:nth-child(1) > b")
                    .as("Товар исчез из корзины после обновления страницы")
                    .shouldHave(text("good1"), Duration.ofSeconds(10));
        });
    }

    @Test
    @DisplayName("Проверка ограничения заказа свыше 300 рублей")
    void ordermorethan300rub() {
        Allure.step("Переход в панель администратора", () -> {
            $("a[href='/admin']").click();
        });
        Allure.step("Авторизация под учетной записью администратора", () -> {
            $("#username").sendKeys(CONFIG.adminLogin());
            $("#password").sendKeys(CONFIG.adminPassword());
            $(".primary").click();
        });
        Allure.step("Создание товара 'newgood' с ценой 1337", () -> {
            $("input#n-name").sendKeys("newgood");
            $("input#n-price").sendKeys("1337");
            $("#add-btn").click();
        });
        Allure.step("Возврат на главную страницу магазина", () -> {
            $("div:nth-child(1) > a").click();
        });

        int price = Allure.step("Получение цены товара 'newgood'", () -> {
            String priceAttr = $("button[data-name='newgood']").getAttribute("data-price");
            return Integer.parseInt(priceAttr != null ? priceAttr : "0");
        });

        int expectedTotalPrice = Allure.step("Добавление товара 'newgood' в корзину на сумму свыше 300 ₽", () -> {
            if (price >= 300) {
                $("button[data-name='newgood']").click();
                return price;
            } else {
                $("button[data-name='newgood']").click();
                $("button[data-name='newgood']").click();
                return price * 2;
            }
        });

        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });

        Allure.step("Нажатие на кнопку оформления заказа", () -> {
            $("#makeOrder").click();
        });

        Allure.step("Проверка появления и текста предупреждения о превышении лимита 300 ₽", () -> {
            String alertText = Selenide.switchTo().alert().getText();
            Assertions.assertThat(alertText)
                    .as("Текст предупреждения не совпадает с ожидаемым")
                    .isEqualTo("[SmartShop]: Денег не хватает! Сумма " + expectedTotalPrice + " ₽ превышает лимит 300 ₽.");
            Selenide.switchTo().alert().accept();
        });
    }
}

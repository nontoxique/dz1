import com.codeborne.selenide.Selenide;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static Config.ConfigProvider.CONFIG;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static io.restassured.RestAssured.given;

@Tag("UItestdz")
public class dz5Task3TestClass {
    private int good1Id;
    private int good2Id;
    private int good3Id;

    @Step("Создание товара '{0}' с ценой {1} через API")
    private int addgoodapi(String name, double price) {
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response = Allure.step("Отправить POST-запрос на создание товара '" + name + "'", () ->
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
        Allure.step("Создание трех тестовых товаров через API", () -> {
            good1Id = addgoodapi("good1", 70);
            good2Id = addgoodapi("good2", 100);
            good3Id = addgoodapi("good3", 120);
        });

        Allure.step("Открытие главной страницы магазина", () -> {
            Selenide.open(CONFIG.baseUrl());
        });
    }

    @AfterEach
    void deleteandclose() {
        Allure.step("Удаление созданных товаров через API (ID: " + good1Id + ", " + good2Id + ", " + good3Id + ")", () -> {
            List.of(good1Id, good2Id, good3Id).forEach(id ->
                    given()
                            .baseUri(CONFIG.baseUrl())
                            .auth().basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                            .delete("/goods/" + id)
            );
        });

        Allure.step("Закрытие браузера", () -> {
            Selenide.closeWebDriver();
        });
    }

    @Test
    @DisplayName("Добавление трех товаров в корзину и оформление заказа")
    public void add3goods() {
        Allure.step("Добавление товаров 'good1', 'good2' и 'good3' в корзину", () -> {
            $("button[data-name='good1']").click();
            $("button[data-name='good2']").click();
            $("button[data-name='good3']").click();
        });

        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });

        Allure.step("Нажатие на кнопку оформления заказа", () -> {
            $("#makeOrder").click();
        });

        Allure.step("Проверка уведомления об успешном принятии заказа", () -> {
            $(byText("Заказ принят в обработку!")).shouldBe(visible);
        });
    }

    @Test
    @DisplayName("Проверка расчета итоговой суммы трех товаров в корзине")
    public void checksum() {
        double expectedTotal = Allure.step("Получение цен товаров и добавление их в корзину", () -> {
            double g1 = Double.parseDouble($("button[data-name='good1']").getAttribute("data-price"));
            $("button[data-name='good1']").click();
            double g2 = Double.parseDouble($("button[data-name='good2']").getAttribute("data-price"));
            $("button[data-name='good2']").click();
            double g3 = Double.parseDouble($("button[data-name='good3']").getAttribute("data-price"));
            $("button[data-name='good3']").click();
            return g1 + g2 + g3;
        });

        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });

        Allure.step("Проверка отображения и значения итоговой суммы (" + (int) expectedTotal + ")", () -> {
            $("#total-price")
                    .shouldBe(visible)
                    .shouldHave(text(String.valueOf((int) expectedTotal)));
        });
    }

    @Test
    @DisplayName("Добавление товара администратором и проверка уведомления")
    public void addasadmin() {
        Allure.step("Переход в панель администратора", () -> {
            $("a[href='/admin']").click();
        });

        Allure.step("Авторизация под учетной записью администратора", () -> {
            $("#username").sendKeys(CONFIG.adminLogin());
            $("#password").sendKeys(CONFIG.adminPassword());
            $(".primary").click();
        });

        Allure.step("Добавление нового товара 'anothernewgood' с ценой 1337", () -> {
            $("input#n-name").sendKeys("anothernewgood");
            $("input#n-price").sendKeys("1337");
            $("#add-btn").click();
        });

        Allure.step("Проверка всплывающего уведомления об успешном добавлении товара", () -> {
            $("#toast-container > div").shouldHave(text("Товар успешно добавлен"));
        });
    }

    @Test
    @DisplayName("Редактирование названия товара администратором")
    public void editgood() {
        Allure.step("Переход в панель администратора", () -> {
            $("a[href='/admin']").click();
        });

        Allure.step("Авторизация под учетной записью администратора", () -> {
            $("#username").sendKeys(CONFIG.adminLogin());
            $("#password").sendKeys(CONFIG.adminPassword());
            $(".primary").click();
        });

        Allure.step("Переименование товара с ID " + good1Id + " на 'renamedgood'", () -> {
            $("#nm-" + good1Id).setValue("renamedgood");
            $("button.btn-upd[data-id='" + good1Id + "']").click();
        });

        Allure.step("Возврат на главную страницу магазина", () -> {
            $("body > div.container > div:nth-child(1) > a").click();
        });

        Allure.step("Проверка нового названия 'renamedgood' у карточки товара с ID " + good1Id, () -> {
            $("#card-" + good1Id).shouldHave(text("renamedgood"));
        });
    }
}

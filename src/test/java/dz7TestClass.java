import Config.ConfigProvider;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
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

import java.util.Map;

import static Config.ConfigProvider.CONFIG;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.sleep;
import static io.restassured.RestAssured.given;

@Tag("UItestdz")
public class dz7TestClass {

    private int good1Id;
    private final SelenideElement cartbutton = $x("//*[@id='open-cart-btn']");

    @BeforeAll
    public static void setUp() {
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
                    .as("Код ответа при создании товара должен быть 200")
                    .isEqualTo(200);
        });

        return response.path("data.id");
    }

    @BeforeEach
    public void prepareData() {
        Allure.step("Создание тестового товара через API", () -> {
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
                    .baseUri(CONFIG.apiUrl())
                    .auth().basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                    .delete("/goods/" + good1Id);
        });

        Allure.step("Закрытие браузера", () -> {
            Selenide.closeWebDriver();
        });
    }

    @Test
    @DisplayName("Добавление товара в корзину перетаскиванием (Drag-and-Drop)")
    void dnd() {
        Allure.step("Перетаскивание карточки товара (ID: " + good1Id + ") в кнопку корзины", () -> {
            sleep(1000);
            SelenideElement firstcard = $x("//*[@id='card-" + good1Id + "']");
            firstcard.dragAndDrop(DragAndDropOptions.to(cartbutton));
            sleep(2000);
        });

        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });

        Allure.step("Проверка наличия товара '" + CONFIG.firstItemName() + "' в корзине", () -> {
            $("#cart-item-" + good1Id + " > div:nth-child(1) > b")
                    .as("Товар не появился в корзине")
                    .shouldHave(text(CONFIG.firstItemName()));
        });
    }

    @Test
    @DisplayName("Удаление товара из корзины и проверка пустой корзины")
    void emptycart() {
        SelenideElement targetButton = $("button[data-name='" + CONFIG.firstItemName() + "']");

        String id = Allure.step("Получение ID товара '" + CONFIG.firstItemName() + "'", () ->
                targetButton.getAttribute("data-id")
        );

        Allure.step("Добавление товара '" + CONFIG.firstItemName() + "' в корзину", () -> {
            targetButton.click();
        });

        Allure.step("Открытие корзины", () -> {
            $("#open-cart-btn").click();
        });

        Allure.step("Проверка наличия добавленного товара в корзине", () -> {
            $("#cart-item-" + id + " > div:nth-child(1) > b")
                    .as("Товар не появился в корзине")
                    .shouldHave(text(CONFIG.firstItemName()));
        });

        Allure.step("Нажатие на кнопку удаления товара из корзины", () -> {
            $("button[data-action='remove'][data-index='0']").click();
        });

        Allure.step("Проверка сообщения о пустой корзине", () -> {
            $("#empty-cart")
                    .as("Товар не исчез из корзины")
                    .shouldHave(text("Пусто"));
        });
    }
}

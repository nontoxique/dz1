import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static Config.ConfigProvider.CONFIG;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

@Tag("APItestdz")
public class dz4Task1TestClass {

    private RequestSpecification basicRQ = new RequestSpecBuilder()
            .setBaseUri(CONFIG.apiUrl())
            .log(LogDetail.ALL)
            .addFilter(new AllureRestAssured())
            .build();

    @Test
    @DisplayName("Получение пустого списка товаров без спецификации")
    void testEmpty200() {
        Response response = step("Отправить запрос на получение списка товаров (page=0, size=10)", () ->
                given()
                        .baseUri(CONFIG.apiUrl())
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .filter(new AllureRestAssured())
                        .when()
                        .get("/goods/list")
        );
        response.then().log().all();

        step("Проверить, что код ответа равен 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        step("Проверить, что список товаров пустой", () -> {
            Assertions.assertThat(response.jsonPath().getList("goods"))
                    .as("Список товаров должен быть пустым")
                    .isEmpty();
        });
    }

    @Test
    @DisplayName("Получение пустого списка товаров со спецификацией")
    void testEmpty200Spec() {
        Response response = step("Отправить запрос на получение списка товаров (page=1, size=10)", () ->
                given()
                        .spec(basicRQ)
                        .queryParam("size", 10)
                        .queryParam("page", 1)
                        .get("/goods/list")
        );
        response.then().log().all();

        step("Проверить, что код ответа равен 200", () -> {
            Assertions.assertThat(response.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        step("Проверить, что список товаров пустой", () -> {
            Assertions.assertThat(response.jsonPath().getList("goods"))
                    .as("Список товаров должен быть пустым")
                    .isEmpty();
        });
    }

    @Test
    @DisplayName("Добавление товара и проверка его наличия в списке")
    void testAddAndGet() {
        String name = "kekus7";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response addResponse = step("Отправить запрос на добавление товара '" + name + "' с ценой " + price, () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );
        addResponse.then().log().all();

        step("Проверить, что код ответа при добавлении равен 200", () -> {
            Assertions.assertThat(addResponse.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        Response listResponse = step("Отправить запрос на получение списка товаров (page=0, size=10)", () ->
                given()
                        .spec(basicRQ)
                        .queryParam("size", 10)
                        .queryParam("page", 0)
                        .get("/goods/list")
        );
        listResponse.then().log().all();

        step("Проверить, что код ответа при получении списка равен 200", () -> {
            Assertions.assertThat(listResponse.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        step("Проверить наличие товара '" + name + "' в списке", () -> {
            Assertions.assertThat(listResponse.jsonPath().getList("goods.name", String.class))
                    .as("В списке должен присутствовать товар " + name)
                    .contains(name);
        });

        step("Проверить цену " + price + " у товара в списке", () -> {
            Assertions.assertThat(listResponse.jsonPath().getList("goods.price", Double.class))
                    .as("В списке должна присутствовать цена " + price)
                    .contains(price);
        });
    }

    @Test
    @DisplayName("Добавление товара и проверка ответа через AssertJ")
    void testAddAndGetAssertj() {
        String name = "kekus8";
        double price = 7000;
        Map<String, Object> body = Map.of(
                "name", name,
                "price", price
        );

        Response response1 = step("Отправить запрос на добавление товара '" + name + "'", () ->
                given()
                        .spec(basicRQ)
                        .contentType(ContentType.JSON)
                        .body(body)
                        .auth()
                        .basic(CONFIG.adminLogin(), CONFIG.adminPassword())
                        .post("/goods/add")
        );

        step("Проверить, что код ответа при добавлении равен 200", () -> {
            Assertions.assertThat(response1.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        Response response2 = step("Отправить запрос на получение списка товаров", () ->
                given()
                        .spec(basicRQ)
                        .queryParam("size", 10)
                        .queryParam("page", 0)
                        .get("/goods/list")
        );

        step("Проверить, что код ответа при получении списка равен 200", () -> {
            Assertions.assertThat(response2.statusCode())
                    .as("Код ответа должен быть 200")
                    .isEqualTo(200);
        });

        step("Проверить наличие товара '" + name + "' в ответе", () -> {
            Assertions.assertThat(response2.jsonPath().getList("goods.name", String.class))
                    .as("В ответе должен содержаться " + name)
                    .contains(name);
        });
    }
}

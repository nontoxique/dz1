import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static Config.ConfigProvider.CONFIG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

@Tag("UItestdz")
public class dz5Task1TestClass {
    WebDriver driver;

    @BeforeEach
    void setup() {
        Allure.step("Открытие браузера и главной страницы магазина", () -> {
            driver = new ChromeDriver();
            driver.get(CONFIG.baseUrl());
        });
    }

    @AfterEach
    void shutdown() {
        Allure.step("Закрытие браузера", () -> {
            if (driver != null) {
                driver.quit();
            }
        });
    }

    @Test
    @DisplayName("Добавление нового товара администратором")
    void addgoodadmin() {
        Allure.step("Переход в панель администратора", () -> {
            driver.findElement(By.cssSelector("a[href='/admin']")).click();
        });

        Allure.step("Авторизация под учетной записью администратора", () -> {
            driver.findElement(By.cssSelector("#username")).sendKeys(CONFIG.adminLogin());
            driver.findElement(By.cssSelector("#password")).sendKeys(CONFIG.adminPassword());
            driver.findElement(By.cssSelector(".primary")).click();
        });

        Allure.step("Создание нового товара 'newgood' с ценой 1337", () -> {
            driver.findElement(By.cssSelector("input#n-name")).sendKeys("newgood");
            driver.findElement(By.cssSelector("input#n-price")).sendKeys("1337");
            driver.findElement(By.cssSelector("#add-btn")).click();
        });

        Allure.step("Возврат на главную страницу магазина", () -> {
            driver.findElement(By.cssSelector("div:nth-child(1) > a")).click();
        });

        WebElement createdGood = Allure.step("Поиск созданного товара 'newgood' на главной странице", () ->
                driver.findElement(By.cssSelector("[data-name='newgood']:not([class='btn'])"))
        );

        Allure.step("Проверка отображения нового товара на главной странице", () -> {
            assertThat(createdGood.isDisplayed())
                    .as("Новый товар не появился на странице")
                    .isTrue();
        });
    }

    @Test
    @DisplayName("Добавление товара в корзину")
    void addtocart() {
        String id = Allure.step("Получение ID товара 'newgood'", () ->
                driver.findElement(By.cssSelector("button[data-name=\"newgood\"]")).getAttribute("data-id")
        );

        Allure.step("Добавление товара 'newgood' в корзину", () -> {
            driver.findElement(By.cssSelector("button[data-name=\"newgood\"]")).click();
        });

        Allure.step("Открытие корзины", () -> {
            driver.findElement(By.cssSelector("#open-cart-btn")).click();
        });

        String actualName = Allure.step("Получение названия товара из корзины", () ->
                driver.findElement(By.cssSelector("#cart-item-" + id + "> div:nth-child(1) > b")).getText()
        );

        Allure.step("Проверка наличия товара 'newgood' в корзине", () -> {
            assertThat(actualName)
                    .as("Товар не появился в корзине")
                    .isEqualTo("newgood");
        });
    }

    @Test
    @DisplayName("Авторизация администратора с неверным паролем")
    void wrongcreds() {
        Allure.step("Переход в панель администратора", () -> {
            driver.findElement(By.cssSelector("a[href='/admin']")).click();
        });

        Allure.step("Попытка авторизации с неверным паролем", () -> {
            driver.findElement(By.cssSelector("#username")).sendKeys("admin");
            driver.findElement(By.cssSelector("#password")).sendKeys("secret124");
            driver.findElement(By.cssSelector(".primary")).click();
        });

        String errorMessage = Allure.step("Получение текста сообщения об ошибке", () ->
                driver.findElement(By.cssSelector(".alert-danger")).getText()
        );

        Allure.step("Проверка сообщения об ошибке авторизации", () -> {
            assertThat(errorMessage)
                    .as("Приняты неверные авторизационные данные")
                    .isEqualTo("Неверные учетные данные пользователя");
        });
    }

    @Test
    @DisplayName("Сохранение товара в корзине после обновления страницы")
    void reloadcart() {
        String id = Allure.step("Получение ID товара 'newgood'", () ->
                driver.findElement(By.cssSelector("button[data-name=\"newgood\"]")).getAttribute("data-id")
        );

        Allure.step("Добавление товара 'newgood' в корзину", () -> {
            driver.findElement(By.cssSelector("button[data-name=\"newgood\"]")).click();
        });

        Allure.step("Открытие корзины", () -> {
            driver.findElement(By.cssSelector("#open-cart-btn")).click();
        });

        Allure.step("Обновление страницы", () -> {
            driver.navigate().refresh();
        });

        String actualText = Allure.step("Ожидание и получение названия товара из корзины после обновления", () -> {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            By cartItemLocator = By.cssSelector("#cart-item-" + id + " > div:nth-child(1) > b");
            try {
                return wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemLocator)).getText();
            } catch (TimeoutException e) {
                fail("Товар исчез из корзины после обновления страницы");
                return "";
            }
        });

        Allure.step("Проверка сохранения товара в корзине после обновления страницы", () -> {
            assertThat(actualText)
                    .as("Название товара в корзине не совпадает")
                    .isEqualTo("newgood");
        });
    }
}

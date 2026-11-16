package dz8;

import Config.ConfigProvider;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.junit.jupiter.api.*;

import static Config.ConfigProvider.CONFIG;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

@Tag("UItestdz")
public class dz8TestClassTask1mainpage {

    @BeforeAll
    public static void setUp() {
        ConfigProvider.logConfig();
    }

    public SelenideElement adminpanel = $x("//a[@href='/admin']");
    public SelenideElement cartbutton = $x("//button[@id='open-cart-btn']");
    public SelenideElement poitem = $x("//button[@data-action='add-to-cart' and @data-name='" + CONFIG.pageobjectitem() + "']");
    public SelenideElement onemorepoitem = $x("//div[@data-name='" + CONFIG.pageobjectitem() + "']//button[@data-action='qty-change' and text()='+']");
    public SelenideElement onelesspoitem = $x("//div[@data-name='" + CONFIG.pageobjectitem() + "']//button[@data-action='qty-change' and text()='-']");
    public SelenideElement changeponumber = $x("//input[//div[@data-name='Предмет']//input[@type='number'] and @type='number' and @min='1']");

    @BeforeEach
    void openchrome() {
        step("Открытие браузера и переход на главную страницу магазина", () -> {
            Selenide.open(CONFIG.baseUrl());
        });
    }

    @AfterEach
    void closeBrowser() {
        step("Закрытие браузера", () -> {
            Selenide.closeWebDriver();
        });
    }

    @Step("Переход в панель администратора")
    public void clickadminpanel() {
        adminpanel.click();
    }

    @Step("Открытие корзины")
    public void opencart() {
        cartbutton.click();
    }

    public void additem() {
        step("Добавление товара " + CONFIG.pageobjectitem() + " в корзину", () -> {
            poitem.click();
        });
    }

    public void plusitem() {
        step("Увеличение количества товара " + CONFIG.pageobjectitem() + " на 1", () -> {
            onemorepoitem.click();
        });
    }

    public void minusitem() {
        step("Уменьшение количества товара " + CONFIG.pageobjectitem() + " на 1", () -> {
            onelesspoitem.click();
        });
    }

    public void insertnumberfor(Integer number) {
        step("Ввод количества " + number + " для товара " + CONFIG.pageobjectitem(), () -> {
            changeponumber.setValue(String.valueOf(number));
        });
    }

    @Test
    public void adminpaneltest() {
        step("Проверка видимости и текста кнопки 'Администрирование'", () -> {
            adminpanel.shouldHave(Condition.text("Администрирование"))
                    .shouldBe(Condition.visible);
        });
    }

    @Test
    public void cartbuttontest() {
        step("Проверка видимости и текста кнопки 'Корзина'", () -> {
            cartbutton.shouldHave(Condition.text("Корзина"))
                    .shouldBe(Condition.visible);
        });
    }

    @Test
    public void itemtest() {
        step("Проверка видимости и текста кнопки 'В корзину' у товара " + CONFIG.pageobjectitem(), () -> {
            poitem.shouldHave(Condition.text("В корзину"))
                    .shouldBe(Condition.visible);
        });
    }

    @Test
    public void onemoreitemtest() {
        step("Проверка видимости кнопки '+' для товара " + CONFIG.pageobjectitem(), () -> {
            onemorepoitem.shouldBe(Condition.visible);
        });
    }

    @Test
    public void onelessitemtest() {
        step("Проверка видимости кнопки '-' для товара " + CONFIG.pageobjectitem(), () -> {
            onelesspoitem.shouldBe(Condition.visible);
        });
    }

    @Test
    public void changenumbertest() {
        step("Проверка видимости поля ввода количества для товара " + CONFIG.pageobjectitem(), () -> {
            changeponumber.shouldBe(Condition.visible);
        });
    }
}

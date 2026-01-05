import locatorsPageObject.OrderFormPageObject;
import locatorsPageObject.RentDetailsPageObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.stream.Stream;

import static locators.HomePageElements.ORDER_BUTTON_BOTTOM;


public class OrderScooterButtonInBottomTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @ParameterizedTest(name = "Браузер: {0}, Данные: {1}")
    @MethodSource("provideTestData")
    public void testOrderScooterFromBottomButton(String browserType,
                                                 String testDataName,
                                                 String firstName, String lastName,
                                                 String address, String metroStation,
                                                 String phone,
                                                 String rentalPeriod, String scooterColor,
                                                 String comment) {

        setupDriver(browserType);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://qa-scooter.praktikum-services.ru/");

        // Принимаем куки если есть
        acceptCookiesIfPresent();

        // Скролл до нижней кнопки "Заказать"
        scrollToBottomOrderButton();

        OrderFormPageObject orderFormPage = new OrderFormPageObject(driver);
        RentDetailsPageObject rentDetailsPage = new RentDetailsPageObject(driver);

        // Клик по нижней кнопке заказа
        driver.findElement(ORDER_BUTTON_BOTTOM).click();

        orderFormPage
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .enterAddress(address)
                .selectMetroStation(metroStation)
                .enterPhone(phone)
                .clickNextButton();


        rentDetailsPage
                .selectDateInFuture(1)
                .selectRentalPeriod(rentalPeriod)
                .selectColor(scooterColor)
                .enterComment(comment)
                .clickOrderButton();

        try {
            Thread.sleep(2000); // Небольшая пауза для отладки
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        confirmOrder();

    }

    private void setupDriver(String browserType) {
        if ("chrome".equals(browserType)) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            driver = new ChromeDriver(options);
        } else {
            driver = new FirefoxDriver();
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
    }

    private void acceptCookiesIfPresent() {
        try {
            By cookieButton = By.xpath("//button[text()='да все привыкли']");
            WebElement cookieBtn = driver.findElement(cookieButton);

            if (cookieBtn.isDisplayed()) {
                cookieBtn.click();
            }
        } catch (NoSuchElementException e) {
            System.out.println("Куки не найдены, продолжаем...");
        } catch (Exception e) {
            System.out.println("Ошибка при принятии куки: " + e.getMessage());
        }
    }

    // Метод для скролла до нижней кнопки
    private void scrollToBottomOrderButton() {
        try {
            WebElement bottomButton = driver.findElement(ORDER_BUTTON_BOTTOM);

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});",
                    bottomButton
            );
            Thread.sleep(500);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("Ошибка при скролле: " + e.getMessage());
        }
    }

    // Метод для подтверждения заказа
    private void confirmOrder() {
        try {
            // Ждем появления модального окна подтверждения
            By confirmModal = By.xpath("//div[contains(@class, 'Order_Modal')]");
            wait.until(ExpectedConditions.visibilityOfElementLocated(confirmModal));

            // Нажимаем кнопку "Да"
            WebElement confirmBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(RentDetailsPageObject.CONFIRM_BUTTON)
            );
            confirmBtn.click();

        } catch (TimeoutException e) {
            System.out.println("Модальное окно не появилось");
        }
    }

    private static Stream<Arguments> provideTestData() {

        Object[][] commonTestData = {
                // Определяем тестовые данные (одинаковые для обоих браузеров)
                {"Набор 1 (нижняя)", "Алексей", "Смирнов", "ул. Пушкина, д. 10",
                        "Черкизовская", "+79998887766",
                        "двое суток", "чёрный жемчуг", "Тестовый заказ с нижней кнопки"},

                {"Набор 2 (нижняя)", "Елена", "Сидорова", "ул. Гагарина, д. 25",
                        "Лубянка", "+79995554433",
                        "пятеро суток", "серая безысходность", "Доставить после 18:00"}
        };
        String[] browsers = {"chrome", "firefox"};

        // Создаем комбинации: каждый браузер × каждый набор данных
        return Stream.of(browsers)
                .flatMap(browser -> Stream.of(commonTestData)
                        .map(data -> {
                            Object[] fullData = new Object[data.length + 1];
                            fullData[0] = browser;  // браузер
                            System.arraycopy(data, 0, fullData, 1, data.length);  // данные
                            return Arguments.of(fullData);
                        })
                );
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }

    }
}
            
import locatorsPageObject.OrderFormPageObject;
import locatorsPageObject.RentDetailsPageObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.time.Duration;
import java.util.stream.Stream;

import static locators.HomePageElements.ORDER_BUTTON_IN_HEADER;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderScooterHeaderButtonTest {
    private WebDriver driver;

    @ParameterizedTest(name = "Браузер: {0}, Данные: {1}")
    @MethodSource("provideTestData")
    public void testOrderScooterFromHeader(String browserType,
                                           String testDataName,
                                           String firstName, String lastName,
                                           String address, String metroStation,
                                           String phone,
                                           String rentalPeriod, String scooterColor,
                                           String comment) {
        setupDriver(browserType);
        driver.get("https://qa-scooter.praktikum-services.ru/");


        OrderFormPageObject orderFormPage = new OrderFormPageObject(driver);
        RentDetailsPageObject rentDetailsPage = new RentDetailsPageObject(driver);

        driver.findElement(ORDER_BUTTON_IN_HEADER).click();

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

        // ЖДЕМ появления модального окна с подтверждением
        try {
            Thread.sleep(2000); // Небольшая пауза для отладки
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


        driver.findElement(RentDetailsPageObject.CONFIRM_BUTTON).click();
        boolean isSuccess = driver.findElement(RentDetailsPageObject.ORDER_SUCCESS).isDisplayed();
        assertTrue(isSuccess, "Не отобразилось подтверждение успешного оформления заказа");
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

    private static Stream<Arguments> provideTestData() {
        // Определяем тестовые данные (одинаковые для обоих браузеров)
        Object[][] commonTestData = {
                {"Набор 1", "Иван", "Иванов", "ул. Ленина, д. 1",
                        "Бульвар Рокоссовского", "+79991112233",
                         "трое суток", "чёрный жемчуг",
                        "Тестовый заказ"},

                {"Набор 2", "Мария", "Петрова", "пр. Мира, д. 15, кв. 42",
                        "Сокольники", "+79994445566",
                        "сутки", "серая безысходность",
                        "Просьба позвонить перед доставкой"}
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
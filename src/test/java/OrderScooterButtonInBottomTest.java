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
import org.openqa.selenium.net.Urls;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import testsBase.TestBase;

import java.time.Duration;
import java.util.stream.Stream;

import static locators.HomePageElements.*;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class OrderScooterButtonInBottomTest extends TestBase {

    @ParameterizedTest(name = "Chrome: {0}")
    @MethodSource("provideTestData")
    public void testOrderScooterFromBottomButton(String testDataName,
                                                 String firstName, String lastName,
                                                 String address, String metroStation,
                                                 String phone,
                                                 String rentalPeriod, String scooterColor,
                                                 String comment) {

        setupChromeDriver();
        performOrderTest(firstName, lastName, address, metroStation, phone,
                rentalPeriod, scooterColor, comment);
    }

        @ParameterizedTest(name = "Firefox: {0}")
        @MethodSource("provideTestData")
        public void testOrderScooterInFirefox (String testDataName,
                String firstName, String lastName,
                String address, String metroStation,
                String phone, String rentalPeriod,
                String scooterColor, String comment){
            setupFirefoxDriver();
            performOrderTest(firstName, lastName, address, metroStation, phone,
                    rentalPeriod, scooterColor, comment);
        }

        private void performOrderTest (String firstName, String lastName,
                String address, String metroStation,
                String phone, String rentalPeriod,
                String scooterColor, String comment){


            driver.get(BASE_URL);
            acceptCookies();

            OrderFormPageObject orderFormPage = new OrderFormPageObject(driver);
            RentDetailsPageObject rentDetailsPage = new RentDetailsPageObject(driver);

            // Скролл до нижней кнопки "Заказать"
            scrollToBottomOrderButton();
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

            rentDetailsPage.clickConfirmOrderButton();
            // ЖДЕМ появления модального окна с подтверждением
            boolean isSuccess = rentDetailsPage.isOrderSuccessDisplayed();
            assertTrue(isSuccess, "Не отобразилось подтверждение успешного оформления заказа");
         }

    private void scrollToBottomOrderButton() {
        // Реализация скролла до нижней кнопки
        WebElement bottomButton = driver.findElement(ORDER_BUTTON_BOTTOM);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});",
                bottomButton
        );
    }

        private static Stream<Arguments> provideTestData () {
            // Определяем тестовые данные (одинаковые для обоих браузеров)
            return Stream.of(
                    Arguments.of("Набор 1", "Иван", "Иванов", "ул. Ленина, д. 1",
                            "Бульвар Рокоссовского", "+79991112233",
                            "трое суток", "чёрный жемчуг",
                            "Тестовый заказ"),

                    Arguments.of("Набор 2", "Мария", "Петрова", "пр. Мира, д. 15, кв. 42",
                            "Сокольники", "+79994445566",
                            "сутки", "серая безысходность",
                            "Просьба позвонить перед доставкой")
            );
        }
    }




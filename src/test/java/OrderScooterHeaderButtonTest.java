import locators.page.object.OrderFormPageObject;
import locators.page.object.RentDetailsPageObject;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tests.base.TestBase;

import java.util.stream.Stream;

import static locators.HomePageElements.BASE_URL;
import static locators.HomePageElements.ORDER_BUTTON_IN_HEADER;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderScooterHeaderButtonTest extends TestBase {

    @ParameterizedTest(name = "Chrome: {0}")
    @MethodSource("provideTestData")
    public void testOrderScooterFromHeader(String testDataName,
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
    public void testOrderScooterInFirefox(String testDataName,
                                          String firstName, String lastName,
                                          String address, String metroStation,
                                          String phone, String rentalPeriod,
                                          String scooterColor, String comment) {
        setupFirefoxDriver();
        performOrderTest(firstName, lastName, address, metroStation, phone,
                rentalPeriod, scooterColor, comment);
    }

    private void performOrderTest(String firstName, String lastName,
                                  String address, String metroStation,
                                  String phone, String rentalPeriod,
                                  String scooterColor, String comment) {


        driver.get(BASE_URL);
        acceptCookies();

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


        rentDetailsPage.clickConfirmOrderButton();
        // ЖДЕМ появления модального окна с подтверждением
        boolean isSuccess = rentDetailsPage.isOrderSuccessDisplayed();
        assertTrue(isSuccess, "Не отобразилось подтверждение успешного оформления заказа");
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


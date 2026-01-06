package locators.page.object;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;



public class RentDetailsPageObject {
    private final WebDriver driver;
    private final WebDriverWait wait;

    //локаторы для даты
    public static final By DATE_INPUT = By.xpath(".//input[@placeholder='* Когда привезти самокат']");
    public static final By CALENDAR = By.className("react-datepicker-popper");

    //локаторы для срока аренды
    public static final By RENTAL_PERIOD_INPUT = By.cssSelector(".Dropdown-root");
    public static final By RENTAL_PERIOD_DROPDOWN = By.cssSelector(".Dropdown-arrow-wrapper");

    //локаторы для цвета
    public static final By BLACK_COLOR_CHECKBOX = By.id("black");
    public static final By GRAY_COLOR_CHECKBOX = By.id("grey");

    //локатор для комментария
    public static final By COMMENT_INPUT = By.xpath(".//input[@placeholder='Комментарий для курьера']");

    //кнопки заказать и вернуться назад
    public static final By ORDER_BUTTON = By.cssSelector("button.Button_Middle__1CSJM:nth-of-type(2)");


    //Доп подтверждение заказа
    public static final By CONFIRM_BUTTON = By.xpath("//button[contains(@class, 'Button_Middle') and text()='Да']");
    public static final By ORDER_SUCCESS = By.xpath("//div[text()='Заказ оформлен']");


    public RentDetailsPageObject(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }


    // Метод для выбора срока аренды
    public RentDetailsPageObject selectRentalPeriod(String period) {
        WebElement dropdownControl = driver.findElement(RENTAL_PERIOD_INPUT);
        dropdownControl.click();
        // Ждем появления выпадающего меню
        wait.until(ExpectedConditions.visibilityOfElementLocated(RENTAL_PERIOD_DROPDOWN));
        // Найти и кликнуть на нужную опцию
        By periodOption = By.xpath("//div[contains(@class, 'Dropdown-menu')]//div[text()='" + period + "']");
        WebElement optionElement = wait.until(ExpectedConditions.elementToBeClickable(periodOption));
        optionElement.click();

        return this;
    }

    // Метод для выбора любой даты по числу
    public RentDetailsPageObject selectDateInFuture(int daysFromNow) {
        driver.findElement(DATE_INPUT).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(CALENDAR));

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate targetDate = today.plusDays(daysFromNow);
        int targetDay = targetDate.getDayOfMonth();

        String dayString = String.format("%d", targetDay);

        By dateLocator = By.xpath(
                "//div[@class='react-datepicker-popper']" +
                        "//div[contains(@class, 'react-datepicker__day')" +
                        " and not(contains(@class, 'react-datepicker__day--outside-month'))" +
                        " and text()='" + dayString + "']"
        );

        try {
            WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(dateLocator));
            dateElement.click();
        } catch (TimeoutException e) {
            // Кликаем на кнопку следующего месяца
            driver.findElement(By.cssSelector(".react-datepicker__navigation--next")).click();

            // Ждем обновления календаря
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'react-datepicker__day--disabled') and text()='" + dayString + "']")));

            WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(dateLocator));
            dateElement.click();
        }
            return this;
        }


        // Выбрать цвет самоката
        public RentDetailsPageObject selectColor (String color){
            String colorLower = color.toLowerCase();
            if (colorLower.contains("чёрный жемчуг") || colorLower.contains("black")) {
                driver.findElement(RentDetailsPageObject.BLACK_COLOR_CHECKBOX).click();
            } else if (colorLower.contains("серая безысходность") || colorLower.contains("gray") || colorLower.contains("grey")) {
                driver.findElement(RentDetailsPageObject.GRAY_COLOR_CHECKBOX).click();
            }
            return this;
        }


        //метод для ввода комментария
        public RentDetailsPageObject enterComment (String comment){
            driver.findElement(RentDetailsPageObject.COMMENT_INPUT).clear();
            driver.findElement(RentDetailsPageObject.COMMENT_INPUT).sendKeys(comment);
            return this;
        }

        // Нажать кнопку "Заказать"
        public RentDetailsPageObject clickOrderButton () {
            driver.findElement(RentDetailsPageObject.ORDER_BUTTON).click();
            return this;
        }

    public RentDetailsPageObject clickConfirmOrderButton() {

            // Ждем появления кнопки подтверждения
            wait.until(ExpectedConditions.elementToBeClickable(CONFIRM_BUTTON)).click();
            return this;
    }

    // Метод для проверки, отображается ли сообщение об успешном оформлении заказа
    public boolean isOrderSuccessDisplayed() {
        try {
            // Ждем появления модального окна с успешным оформлением
            WebElement successElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(ORDER_SUCCESS));
            return successElement.isDisplayed();
        } catch (TimeoutException e) {
            System.err.println("Order success message not displayed: " + e.getMessage());
            return false;
        }
    }

    // Метод для получения текста сообщения об успехе
    public String getOrderSuccessMessage() {
        try {
            WebElement successElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(ORDER_SUCCESS));
            return successElement.getText();
        } catch (TimeoutException e) {
            System.err.println("Cannot get success message: " + e.getMessage());
            return "";
        }
    }
    }


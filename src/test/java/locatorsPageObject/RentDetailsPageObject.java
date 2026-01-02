package locatorsPageObject;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;



public class RentDetailsPageObject {
    private final WebDriver driver;
    private final WebDriverWait wait;

    //локаторы для даты
    public static final By dateInput = By.xpath(".//input[@placeholder='* Когда привезти самокат']");
    public static final By calendar = By.className("react-datepicker-popper");

    //локаторы для срока аренды
    public static final By rentalPeriodInput = By.cssSelector(".Dropdown-root");
    public static final By rentalPeriodDropdown = By.cssSelector(".Dropdown-arrow-wrapper");

    //локаторы для цвета
    public static final By blackColorCheckbox = By.id("black");
    public static final By grayColorCheckbox = By.id("grey");

    //локатор для комментария
    public static final By commentInput = By.xpath(".//input[@placeholder='Комментарий для курьера']");

    //кнопки заказать и вернуться назад
    public static final By orderButton = By.cssSelector("button.Button_Middle__1CSJM:nth-of-type(2)");


    //Доп подтверждение заказа
    public static final By confirmButton = By.xpath("//button[contains(@class, 'Button_Middle') and text()='Да']");
    public static final By orderSuccess = By.xpath("//div[text()='Заказ оформлен']");


    public RentDetailsPageObject(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }


    // Метод для выбора срока аренды
    public RentDetailsPageObject selectRentalPeriod(String period) {
        WebElement dropdownControl = driver.findElement(rentalPeriodInput);
        dropdownControl.click();
        // Ждем появления выпадающего меню
        wait.until(ExpectedConditions.visibilityOfElementLocated(rentalPeriodDropdown));
        // Найти и кликнуть на нужную опцию
        By periodOption = By.xpath("//div[contains(@class, 'Dropdown-menu')]//div[text()='" + period + "']");
        WebElement optionElement = wait.until(ExpectedConditions.elementToBeClickable(periodOption));
        optionElement.click();

        return this;
    }

    // Метод для выбора любой даты по числу
    public RentDetailsPageObject selectDateInFuture(int daysFromNow) {
        driver.findElement(dateInput).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(calendar));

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
            driver.findElement(dateLocator).click();
        } catch (NoSuchElementException e) {
            // Кликаем на кнопку следующего месяца
            driver.findElement(By.cssSelector(".react-datepicker__navigation--next")).click();

            // Ждем обновления календаря
            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }

            driver.findElement(dateLocator).click();
        }
            return this;
        }


        // Выбрать цвет самоката
        public RentDetailsPageObject selectColor (String color){
            String colorLower = color.toLowerCase();
            if (colorLower.contains("чёрный жемчуг") || colorLower.contains("black")) {
                driver.findElement(RentDetailsPageObject.blackColorCheckbox).click();
            } else if (colorLower.contains("серая безысходность") || colorLower.contains("gray") || colorLower.contains("grey")) {
                driver.findElement(RentDetailsPageObject.grayColorCheckbox).click();
            }
            return this;
        }


        //метод для ввода комментария
        public RentDetailsPageObject enterComment (String comment){
            driver.findElement(RentDetailsPageObject.commentInput).clear();
            driver.findElement(RentDetailsPageObject.commentInput).sendKeys(comment);
            return this;
        }

        // Нажать кнопку "Заказать"
        public RentDetailsPageObject clickOrderButton () {
            driver.findElement(RentDetailsPageObject.orderButton).click();
            return this;
        }
    }


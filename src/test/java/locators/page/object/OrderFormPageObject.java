package locators.page.object;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OrderFormPageObject {
    private WebDriver driver;
    private final WebDriverWait wait;

    //Локаторы для формы данных клиента
    public static final By FIRST_NAME_INPUT = By.xpath(".//input[@placeholder='* Имя']");
    public static final By LAST_NAME_INPUT = By.xpath(".//input[@placeholder='* Фамилия']");
    public static final By ADDRESS_INPUT = By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']");
    public static final By METRO_SELECT = By.xpath(".//input[@placeholder='* Станция метро']");
    public static final By PHONE_INPUT = By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']");

    //кнопка "Далее" после заполнения формы
    public static final By NEXT_BUTTON = By.xpath(".//button[text()='Далее']");

    public OrderFormPageObject(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    //Заполнение имени клиента
    public OrderFormPageObject enterFirstName(String firstName){
    driver.findElement(FIRST_NAME_INPUT).clear();
    driver.findElement(FIRST_NAME_INPUT).sendKeys(firstName);
    return this;
}

    //Заполнение фамилии
    public OrderFormPageObject enterLastName(String lastName){
        driver.findElement(LAST_NAME_INPUT).clear();
        driver.findElement(LAST_NAME_INPUT).sendKeys(lastName);
        return this;
    }

    //Заполнение адреса
    public OrderFormPageObject enterAddress(String address){
        driver.findElement(ADDRESS_INPUT).clear();
        driver.findElement(ADDRESS_INPUT).sendKeys(address);
        return this;
    }

    //Выбор станции метро из списка
    public OrderFormPageObject selectMetroStation(String stationName) {
        WebElement metroField = wait.until(ExpectedConditions.elementToBeClickable(METRO_SELECT));
        metroField.click();
        metroField.sendKeys(stationName);

        By stationLocator = By.xpath(".//div[text()='" + stationName + "']");
        WebElement station = wait.until(ExpectedConditions.elementToBeClickable(stationLocator));
        station.click();
        return this;
    }

    //заполнение номера телефона
    public OrderFormPageObject enterPhone(String phone) {
        driver.findElement(PHONE_INPUT).clear();
        driver.findElement(PHONE_INPUT).sendKeys(phone);
        return this;
    }

    //Продолжить оформление
    public OrderFormPageObject clickNextButton() {
        driver.findElement(NEXT_BUTTON).click();
        return this;
    }

}

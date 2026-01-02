package locatorsPageObject;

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
    public static final By firstNameInput = By.xpath(".//input[@placeholder='* Имя']");
    public static final By lastNameInput = By.xpath(".//input[@placeholder='* Фамилия']");
    public static final By addressInput = By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']");
    public static final By metroSelect = By.xpath(".//input[@placeholder='* Станция метро']");
    public static final By phoneInput = By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']");

    //кнопка "Далее" после заполнения формы
    public static final By nextButton = By.xpath(".//button[text()='Далее']");

    public OrderFormPageObject(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    //Заполнение имени клиента
    public OrderFormPageObject enterFirstName(String firstName){
    driver.findElement(firstNameInput).clear();
    driver.findElement(firstNameInput).sendKeys(firstName);
    return this;
}

    //Заполнение фамилии
    public OrderFormPageObject enterLastName(String lastName){
        driver.findElement(lastNameInput).clear();
        driver.findElement(lastNameInput).sendKeys(lastName);
        return this;
    }

    //Заполнение адреса
    public OrderFormPageObject enterAddress(String address){
        driver.findElement(addressInput).clear();
        driver.findElement(addressInput).sendKeys(address);
        return this;
    }

    //Выбор станции метро из списка
    public OrderFormPageObject selectMetroStation(String stationName) {
        WebElement metroField = wait.until(ExpectedConditions.elementToBeClickable(metroSelect));
        metroField.click();
        metroField.sendKeys(stationName);

        By stationLocator = By.xpath(".//div[text()='" + stationName + "']");
        WebElement station = wait.until(ExpectedConditions.elementToBeClickable(stationLocator));
        station.click();
        return this;
    }

    //заполнение номера телефона
    public OrderFormPageObject enterPhone(String phone) {
        driver.findElement(phoneInput).clear();
        driver.findElement(phoneInput).sendKeys(phone);
        return this;
    }

    //Продолжить оформление
    public OrderFormPageObject clickNextButton() {
        driver.findElement(nextButton).click();
        return this;
    }

}

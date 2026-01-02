package locatorsPageObject;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FAQPageObject {
    private final WebDriver driver;
    private final WebDriverWait wait;


    //Вопрос №1
    public static final By question1 = By.id("accordion__heading-0");
    //Ответ №1
    public static final By answer1 = By.id("accordion__panel-0");

    //Вопрос №2
    public static final By question2 = By.id("accordion__heading-1");
    //Ответ №2
    public static final By answer2 = By.id("accordion__panel-1");

    //Вопрос №3
    public static final By question3 = By.id("accordion__heading-2");
    //Ответ №3
    public static final By answer3 = By.id("accordion__panel-2");

    //Вопрос №4
    public static final By question4 = By.id("accordion__heading-3");
    //Ответ №4
    public static final By answer4 = By.id("accordion__panel-3");

    //Вопрос №5
    public static final By question5 = By.id("accordion__heading-4");
    //Ответ №5
    public static final By answer5 = By.id("accordion__panel-4");

    //Вопрос №6
    public static final By question6 = By.id("accordion__heading-5");
    //Ответ №6
    public static final By answer6 = By.id("accordion__panel-5");

    //Вопрос №7
    public static final By question7 = By.id("accordion__heading-6");
    //Ответ №7
    public static final By answer7 = By.id("accordion__panel-6");

    //Вопрос №8
    public static final By question8 = By.id("accordion__heading-7");
    //Ответ №8
    public static final By answer8 = By.id("accordion__panel-7");

    public FAQPageObject(WebDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
}

public String getAnswer(By questionLocator, By answerLocator) {
    driver.findElement(questionLocator).click();
    return driver.findElement(answerLocator).getText();
}

}


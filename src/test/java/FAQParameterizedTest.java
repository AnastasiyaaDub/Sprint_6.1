import locatorsPageObject.FAQPageObject;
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
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FAQParameterizedTest {
    private WebDriver driver;
    private FAQPageObject faqPageObject;


    private void setUp(String browser) {
        if (browser.equals("chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--start-maximized");
            driver = new ChromeDriver();
        } else {
            driver = new FirefoxDriver();
        }
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://qa-scooter.praktikum-services.ru/");

        acceptCookies();

        faqPageObject = new FAQPageObject(driver);
    }

    private void acceptCookies() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
            By cookieButton = By.xpath("//button[text()='да все привыкли']");

            List<WebElement> buttons = driver.findElements(cookieButton);
            if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].scrollIntoView(true);", buttons.get(0));
                js.executeScript("arguments[0].click();", buttons.get(0));

                wait.until(ExpectedConditions.invisibilityOfElementLocated(cookieButton));
                System.out.println("Cookies accepted successfully");
            } else {
                System.out.println("Cookie button not visible or already accepted");
            }
        } catch (Exception e) {
            System.out.println("Cookie handling (non-critical): " + e.getMessage());
        }
    }


    @ParameterizedTest(name = "Chrome: проверка вопроса")
    @MethodSource("faqDataProvider")
    public void testFAQInChrome(By questionLocator, By answerLocator,
                                String expectedQuestion, String expectedAnswer) {
        setUp("chrome");
        try {
            acceptCookies();
            testFAQQuestionAnswer(questionLocator, answerLocator, expectedQuestion, expectedAnswer);
        } finally {
            tearDown();
        }
    }

    @ParameterizedTest(name = "Firefox: проверка вопроса")
    @MethodSource("faqDataProvider")
    public void testFAQInFirefox(By questionLocator, By answerLocator,
                                 String expectedQuestion, String expectedAnswer) {
        setUp("Firefox");
        try {
            acceptCookies();
            testFAQQuestionAnswer(questionLocator, answerLocator, expectedQuestion, expectedAnswer);
        } finally {
            tearDown();
        }
    }


    public void testFAQQuestionAnswer(By questionLocator, By answerLocator,
                                      String expectedQuestion, String expectedAnswer) {
        WebElement questionElement = driver.findElement(questionLocator);

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});",
                questionElement);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String actualQuestion = questionElement.getText().trim();
        assertEquals(expectedQuestion, actualQuestion, "Текст вопроса не совпадает");

        String actualAnswer = getAnswerWithRetry(questionElement, answerLocator);
        assertEquals(expectedAnswer, actualAnswer, "Текст ответа не совпадает");
    }

    private String getAnswerWithRetry(WebElement questionElement, By answerLocator) {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                System.out.println("Attempt " + attempt + " to get answer");

                clickQuestionSafely(questionElement);

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
                WebElement answerElement = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(answerLocator));

                String answerText = answerElement.getText().trim();
                if (!answerText.isEmpty()) {
                    return answerText;
                }

            } catch (Exception e) {
                System.out.println("Attempt " + attempt + " failed: " + e.getMessage());
                if (attempt == maxAttempts) {
                    return ""; // возвращаем пустую строку после всех попыток
                }

                try {
                    Thread.sleep(300);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return "";
    }

    private void clickQuestionSafely(WebElement questionElement) {
        try {
            questionElement.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", questionElement);
        }

        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }



            static Stream<Arguments> faqDataProvider() {
                return Stream.of(
                        Arguments.of(
                                FAQPageObject.QUESTION_1, FAQPageObject.ANSWER_1,
                                "Сколько это стоит? И как оплатить?",
                                "Сутки — 400 рублей. Оплата курьеру — наличными или картой."),
                        Arguments.of(
                                FAQPageObject.QUESTION_2, FAQPageObject.ANSWER_2,
                                "Хочу сразу несколько самокатов! Так можно?",
                                "Пока что у нас так: один заказ — один самокат. Если хотите покататься с друзьями," +
                                        " можете просто сделать несколько заказов — один за другим."),
                        Arguments.of(
                                FAQPageObject.QUESTION_3, FAQPageObject.ANSWER_3,
                                "Как рассчитывается время аренды?",
                                "Допустим, вы оформляете заказ на 8 мая. Мы привозим самокат 8 мая в течение дня. Отсчёт времени аренды начинается с момента, когда вы оплатите заказ курьеру. Если мы привезли самокат 8 мая в 20:30, суточная аренда закончится 9 мая в 20:30."),

                        Arguments.of(FAQPageObject.QUESTION_4, FAQPageObject.ANSWER_4,
                                "Можно ли заказать самокат прямо на сегодня?",
                                "Только начиная с завтрашнего дня. Но скоро станем расторопнее."),
                        Arguments.of(FAQPageObject.QUESTION_5, FAQPageObject.ANSWER_5,
                                "Можно ли продлить заказ или вернуть самокат раньше?",
                                "Пока что нет! Но если что-то срочное — всегда можно позвонить в поддержку по красивому номеру 1010."),
                        Arguments.of(FAQPageObject.QUESTION_6, FAQPageObject.ANSWER_6,
                                "Вы привозите зарядку вместе с самокатом?",
                                "Самокат приезжает к вам с полной зарядкой. Этого хватает на восемь суток — даже если будете кататься без передышек и во сне. Зарядка не понадобится."),
                        Arguments.of(FAQPageObject.QUESTION_7, FAQPageObject.ANSWER_7,
                                "Можно ли отменить заказ?",
                                "Да, пока самокат не привезли. Штрафа не будет, объяснительной записки тоже не попросим. Все же свои."),
                        Arguments.of(FAQPageObject.QUESTION_8, FAQPageObject.ANSWER_8,
                                "Я живу за МКАДом, привезёте?",
                                "Да, обязательно. Всем самокатов! И Москве, и Московской области.")

                );
            }
            @AfterEach
            public void tearDown () {
                if (driver != null) {
                    driver.quit();
                }
            }
        }




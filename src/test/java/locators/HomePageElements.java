package locators;

import org.openqa.selenium.By;

public class HomePageElements {

    //кнопка "Заказать" в верхней части страницы (Header)
    public static final By ORDER_BUTTON_IN_HEADER = By.xpath("//button[contains(@class, 'Button_Button__ra12g') and not(contains(@class, 'Button_Middle'))]");

    //кнопка "Заказать" в нижней части страницы (после скрола, ниже инструкции "Как это работает")
    public static final By ORDER_BUTTON_BOTTOM = By.xpath("//button[contains(@class, 'Button_Button__ra12g') and contains(@class, 'Button_Middle')]");

}

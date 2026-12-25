package guru.qa.niffler.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {
    private final SelenideElement mainElement = $("#login-form");
    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement submitBtn = $("#login-button");

    @Step
    public MainPage login(String username, String password) {
        usernameInput.val(username);
        passwordInput.val(password);
        submitBtn.click();
        return new MainPage();
    }

    @Step
    public LoginPage loginNegative(String username, String password) {
        usernameInput.val(username);
        passwordInput.val(password);
        submitBtn.click();
        return this;
    }
    @Step("Check that Login page is loaded")
    public LoginPage checkThatPageLoaded() {
        mainElement.shouldBe(visible);
        return this;
    }
    @Step
    public LoginPage assertErrorMessage(String errorMessage) {
       mainElement.find(By.className("form__error")).shouldHave(text(errorMessage));
        return this;
    }

}

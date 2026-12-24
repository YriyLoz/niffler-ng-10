package guru.qa.niffler.page;


import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.page;

public class RegistrationPage {
    private final SelenideElement mainElement = $(By.id("register-form"));
    private final String usernameInput = "input[name='username']";
    private final String passwordInput = "input[name='password']";
    private final String confirmPasswordInput = "input[name='passwordSubmit']";
    private final String registerBtn = "button[type='submit']";

    @Step
    public MainPage registrationUser(String username, String password) {
        setUsername(username)
                .setPassword(password)
                .setConfirmPassword(password)
                .clickRegisterBtn();
        return page(MainPage.class);
    }

    @Step
    public RegistrationPage registrationUserNegative(String username, String password, String confirmPassword) {
        setUsername(username)
                .setPassword(password)
                .setConfirmPassword(confirmPassword)
                .clickRegisterBtn();
        return this;
    }

    @Step
    public RegistrationPage assertError(String error) {
        $(By.className("form__error")).shouldHave(text(error));
        return this;
    }

    @Step("Set username: {username}")
    public RegistrationPage setUsername(String username) {
        mainElement.$(usernameInput).val(username);
        return this;
    }

    @Step("Set password: {password}")
    public RegistrationPage setPassword(String password) {
        mainElement.$(passwordInput).val(password);
        return this;
    }

    @Step("Set confirm password: {password}")
    public RegistrationPage setConfirmPassword(String password) {
        mainElement.$(confirmPasswordInput).val(password);
        return this;
    }

    @Step("Click register button")
    public RegistrationPage clickRegisterBtn() {
        mainElement.$(registerBtn).click();
        return this;
    }


}

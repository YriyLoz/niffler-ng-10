package guru.qa.niffler.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Selenide.$;

public class ProfilePage {
    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement nameInput = $("#name");
    private final SelenideElement photoInput = $("#image__input");
    private final SelenideElement categoryInput = $("#category");
    private final SelenideElement saveBtn = $("button[type='submit']");

    @Step("Set name: {name}")
    public ProfilePage setName(String name) {
        nameInput.val(name);
        return this;
    }

    @Step("Upload photo: {path}")
    public ProfilePage uploadPhoto(String path) {
        photoInput.uploadFromClasspath(path);
        return this;
    }

    @Step("Add category: {category}")
    public ProfilePage addCategory(String category) {
        categoryInput.val(category).pressEnter();
        return this;
    }

    @Step("Save profile")
    public ProfilePage save() {
        saveBtn.click();
        return this;
    }

    @Step("Check username: {username}")
    public ProfilePage checkUsername(String username) {
        usernameInput.shouldHave(value(username));
        return this;
    }
}
}

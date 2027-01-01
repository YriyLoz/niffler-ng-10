package guru.qa.niffler.service;

import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.SpendJson;

import java.util.Optional;

public interface SpendClient {

    SpendJson createSpend(SpendJson spend);

    SpendJson editSpend(SpendJson spendJson);

    SpendJson getSpend(String id, String userName);

    void removeSpends(String username, String... spendIds);

    CategoryJson updateCategory(CategoryJson categoryJson);

    CategoryJson createCategory(CategoryJson category);

    Optional<CategoryJson> findCategoryByNameAndUsername(String categoryName, String username);

}

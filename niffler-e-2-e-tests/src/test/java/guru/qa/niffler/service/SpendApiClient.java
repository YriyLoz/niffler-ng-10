package guru.qa.niffler.service;

import guru.qa.niffler.api.SpendApi;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.CurrencyValues;
import guru.qa.niffler.model.SpendJson;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpendApiClient implements SpendClient {
    private static final SpendApi SPEND_API = new Retrofit.Builder()
            .baseUrl(Config.getInstance().spendApiUrl())
            .addConverterFactory(JacksonConverterFactory.create())
            .build()
            .create(SpendApi.class);

    @Override
    public SpendJson createSpend(SpendJson spend) {
        Response<SpendJson> response;
        try {
            response = SPEND_API.addSpend(spend).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to create spend via API", e);
        }
        assertEquals(201, response.code(), "Failed to create spend via API");
        return response.body();
    }

    @Override
    public CategoryJson createCategory(CategoryJson category) {
        Response<CategoryJson> response;
        try {
            response = SPEND_API.addCategory(category).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to create category via API", e);
        }
        assertEquals(200, response.code(), "Failed to create category via API");
        return response.body();
    }

    public SpendJson editSpend(SpendJson spendJson) {
        Response<SpendJson> response;
        try {
            response = SPEND_API.editSpend(spendJson).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to edit spend via API", e);
        }
        assertEquals(200, response.code(), "Failed to edit spend via API");
        return response.body();
    }

    public SpendJson getSpend(String id, String username) {
        Response<SpendJson> response;
        try {
            response = SPEND_API.getSpendById(id, username).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to get spend via API", e);
        }
        assertEquals(200, response.code(), "Failed to get spend via API");
        return response.body();
    }

    public void removeSpends(String username, String... spendIds) {
        Response<Void> response;
        try {
            response = SPEND_API.removeSpends(username, List.of(spendIds)).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to remove spends via API", e);
        }
        assertEquals(202, response.code(), "Failed to remove spends via API");
    }

    public List<SpendJson> allSpends(String username, CurrencyValues filterCurrency, String from, String to) {
        Response<List<SpendJson>> response;
        try {
            response = SPEND_API.getAllSpend(username, filterCurrency, from, to).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to get all spends via API", e);
        }
        assertEquals(200, response.code(), "Failed to get all spends via API");
        return response.body();
    }

    public CategoryJson updateCategory(CategoryJson category) {
        Response<CategoryJson> response;
        try {
            response = SPEND_API.updateCategory(category).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to update category via API", e);
        }
        assertEquals(200, response.code(), "Failed to update category via API");
        return response.body();
    }

    public List<CategoryJson> allCategories(String username, Boolean excludeArchived) {
        Response<List<CategoryJson>> response;
        try {
            response = SPEND_API.getAllCategories(username, excludeArchived).execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to get all categories via API", e);
        }
        assertEquals(200, response.code(), "Failed to get all categories via API");
        return response.body();
    }

    @Override
    public Optional<CategoryJson> findCategoryByNameAndUsername(String categoryName, String username) {
        return allCategories(username, false).stream()
                .filter(category -> category.name().equals(categoryName))
                .findFirst();
    }
}

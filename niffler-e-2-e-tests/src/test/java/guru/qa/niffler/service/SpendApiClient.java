package guru.qa.niffler.service;

import guru.qa.niffler.api.SpendApi;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.SpendJson;
import retrofit2.Response;
import retrofit2.Retrofit;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpendApiClient implements SpendClient {
    private static final SpendApi SPEND_API = new Retrofit.Builder()
            .baseUrl("http://localhost:8080/")
            .build()
            .create(SpendApi.class);

    @Override
    public SpendJson createSpend(SpendJson spend) {
        Response<SpendJson> response;
        try {
            response = SPEND_API
                    .addSpend(spend)
                    .execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to create spend via API", e);
        }
        assertEquals(200, response.code(), "Failed to create spend via API");
        return response.body();
    }

    @Override
    public CategoryJson createCategory(CategoryJson category) {
        Response<CategoryJson> response;
        SPEND_API.addCategory(category);
        try {
            response = SPEND_API
                    .addCategory(category)
                    .execute();
        } catch (IOException e) {
            throw new AssertionError("Failed to create category via API", e);
        }
        assertEquals(200, response.code(), "Failed to create category via API");
        return response.body();
    }

    @Override
    public Optional<CategoryJson> findCategoryByNameAndUsername(String categoryName, String username) {
        SPEND_API.getAllCategories(username, false);
        try {
            Response<List<CategoryJson>> response = SPEND_API
                    .getAllCategories(username, false)
                    .execute();
            if (response.isSuccessful() && response.body() != null) {
                return response.body().stream()
                        .filter(category -> category.name().equals(categoryName))
                        .findFirst();
            } else {
                throw new AssertionError("Failed to retrieve categories via API");
            }
        } catch (IOException e) {
            throw new AssertionError("Failed to retrieve categories via API", e);
        }
    }
}

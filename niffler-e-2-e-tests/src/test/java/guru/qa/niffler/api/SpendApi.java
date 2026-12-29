package guru.qa.niffler.api;

import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.SpendJson;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface SpendApi {
    @POST("internal/spends/add")
    Call<SpendJson> addSpend(@Body SpendJson spend);

    @PATCH("internal/spends/edit")
    Call<SpendJson> editSpend(@Body SpendJson spend);

    @GET("internal/spends/{id}")
    Call<SpendJson> getSpendById(@Path("id") Long id);

    @GET("internal/spends/all")
    Call<SpendJson> getAllSpend();

    @DELETE("internal/spends/remove")
    List<String> removeSpends();

    @POST("internal/categories/add")
    Call<CategoryJson> addCategories(@Body CategoryJson category);

    @PATCH("internal/categories/update")
    Call<CategoryJson> updateCategories(@Body CategoryJson category);

    @GET("internal/categories/all")
    Call<CategoryJson> getAllCategorise();
}

package ma.projet.restclient;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @GET("accounts")
    Call<List<BankAccount>> getAllAccounts();

    @POST("accounts")
    Call<BankAccount> createAccount(@Body BankAccount account);

    @PUT("accounts/{id}")
    Call<BankAccount> updateAccount(@Path("id") Long id, @Body BankAccount account);

    @DELETE("accounts/{id}")
    Call<Void> deleteAccount(@Path("id") Long id);
}

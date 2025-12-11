package ma.projet.restclient;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements AccountAdapter.OnAccountActionListener {

    private RecyclerView recyclerView;
    private AccountAdapter adapter;
    private List<BankAccount> accounts = new ArrayList<>();
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AccountAdapter(accounts, this);
        recyclerView.setAdapter(adapter);

        Button addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(v -> showAddEditDialog(null));

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadAccounts();
    }

    private void loadAccounts() {
        apiService.getAllAccounts().enqueue(new Callback<List<BankAccount>>() {
            @Override
            public void onResponse(Call<List<BankAccount>> call, Response<List<BankAccount>> response) {
                if (response.isSuccessful()) {
                    accounts.clear();
                    accounts.addAll(response.body());
                    adapter.updateAccounts(accounts);
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load accounts", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<BankAccount>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddEditDialog(BankAccount account) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit, null);
        builder.setView(view);

        EditText accountNumberEdit = view.findViewById(R.id.accountNumberEdit);
        EditText balanceEdit = view.findViewById(R.id.balanceEdit);
        EditText ownerNameEdit = view.findViewById(R.id.ownerNameEdit);

        if (account != null) {
            accountNumberEdit.setText(account.getAccountNumber());
            balanceEdit.setText(String.valueOf(account.getBalance()));
            ownerNameEdit.setText(account.getOwnerName());
            builder.setTitle("Edit Account");
        } else {
            builder.setTitle("Add Account");
        }

        builder.setPositiveButton(account != null ? "Update" : "Add", (dialog, which) -> {
            String accountNumber = accountNumberEdit.getText().toString();
            double balance = Double.parseDouble(balanceEdit.getText().toString());
            String ownerName = ownerNameEdit.getText().toString();

            BankAccount newAccount = new BankAccount();
            newAccount.setAccountNumber(accountNumber);
            newAccount.setBalance(balance);
            newAccount.setOwnerName(ownerName);

            if (account != null) {
                newAccount.setId(account.getId());
                updateAccount(newAccount);
            } else {
                createAccount(newAccount);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void createAccount(BankAccount account) {
        apiService.createAccount(account).enqueue(new Callback<BankAccount>() {
            @Override
            public void onResponse(Call<BankAccount> call, Response<BankAccount> response) {
                if (response.isSuccessful()) {
                    loadAccounts();
                    Toast.makeText(MainActivity.this, "Account created", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to create account", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BankAccount> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateAccount(BankAccount account) {
        apiService.updateAccount(account.getId(), account).enqueue(new Callback<BankAccount>() {
            @Override
            public void onResponse(Call<BankAccount> call, Response<BankAccount> response) {
                if (response.isSuccessful()) {
                    loadAccounts();
                    Toast.makeText(MainActivity.this, "Account updated", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to update account", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BankAccount> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(BankAccount account) {
        showAddEditDialog(account);
    }

    @Override
    public void onDelete(BankAccount account) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete this account?")
                .setPositiveButton("Yes", (dialog, which) -> deleteAccount(account))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteAccount(BankAccount account) {
        apiService.deleteAccount(account.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    loadAccounts();
                    Toast.makeText(MainActivity.this, "Account deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

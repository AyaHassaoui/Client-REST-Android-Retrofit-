package ma.projet.restclient;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.databinding.ActivityMainBinding;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements
        CompteAdapter.OnDeleteClickListener,
        CompteAdapter.OnUpdateClickListener {

    private ActivityMainBinding binding;
    private CompteAdapter adapter;
    private String currentFormat = "JSON";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new CompteAdapter(this, this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        binding.formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFormat = (checkedId == R.id.radioJson) ? "JSON" : "XML";
            loadData(currentFormat);
        });

        binding.fabAdd.setOnClickListener(v -> showAddDialog());

        loadData(currentFormat);
    }

    private void loadData(String format) {
        CompteRepository repo = new CompteRepository(format);
        repo.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateData(response.body());
                } else {
                    toast("Réponse vide");
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                toast("Erreur: " + t.getMessage());
            }
        });
    }

    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        TextInputEditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter un compte")
                .setView(dialogView)
                .setPositiveButton("Ajouter", (d, which) -> {
                    String soldeStr = etSolde.getText() != null ? etSolde.getText().toString().trim() : "";
                    if (soldeStr.isEmpty()) { toast("Solde obligatoire"); return; }

                    String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant) ? "COURANT" : "EPARGNE";
                    Compte compte = new Compte(null, Double.parseDouble(soldeStr), type, nowDate());

                    new CompteRepository("JSON").addCompte(compte, new Callback<Compte>() {
                        @Override public void onResponse(Call<Compte> call, Response<Compte> response) {
                            if (response.isSuccessful()) { toast("Compte ajouté"); loadData(currentFormat); }
                            else toast("Erreur ajout");
                        }
                        @Override public void onFailure(Call<Compte> call, Throwable t) { toast("Erreur: " + t.getMessage()); }
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String nowDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
    }

    @Override
    public void onDeleteClick(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Supprimer le compte ID=" + compte.getId() + " ?")
                .setPositiveButton("Oui", (d, w) -> {
                    new CompteRepository("JSON").deleteCompte(compte.getId(), new Callback<Void>() {
                        @Override public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) { toast("Supprimé"); loadData(currentFormat); }
                            else toast("Erreur suppression");
                        }
                        @Override public void onFailure(Call<Void> call, Throwable t) { toast("Erreur: " + t.getMessage()); }
                    });
                })
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onUpdateClick(Compte compte) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        TextInputEditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        etSolde.setText(String.valueOf(compte.getSolde()));
        if ("COURANT".equalsIgnoreCase(compte.getType())) typeGroup.check(R.id.radioCourant);
        else typeGroup.check(R.id.radioEpargne);

        new AlertDialog.Builder(this)
                .setTitle("Modifier un compte")
                .setView(dialogView)
                .setPositiveButton("Modifier", (d, which) -> {
                    String soldeStr = etSolde.getText() != null ? etSolde.getText().toString().trim() : "";
                    if (soldeStr.isEmpty()) { toast("Solde obligatoire"); return; }

                    String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant) ? "COURANT" : "EPARGNE";
                    compte.setSolde(Double.parseDouble(soldeStr));
                    compte.setType(type);

                    new CompteRepository("JSON").updateCompte(compte.getId(), compte, new Callback<Compte>() {
                        @Override public void onResponse(Call<Compte> call, Response<Compte> response) {
                            if (response.isSuccessful()) { toast("Modifié"); loadData(currentFormat); }
                            else toast("Erreur modification");
                        }
                        @Override public void onFailure(Call<Compte> call, Throwable t) { toast("Erreur: " + t.getMessage()); }
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}

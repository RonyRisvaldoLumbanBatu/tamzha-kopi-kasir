package com.tamzhakopi.kasir.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

import java.util.List;

public class KelolaBahanViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;

    public KelolaBahanViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
    }

    public LiveData<List<Bahan>> getAllBahan() {
        return repository.getBahan();
    }

    public void simpanBahan(Bahan bahan) {
        repository.simpanBahan(bahan);
    }

    public void hapusBahan(Bahan bahan) {
        repository.hapusBahan(bahan);
    }
}

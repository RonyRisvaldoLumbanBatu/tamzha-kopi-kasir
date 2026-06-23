package com.tamzhakopi.kasir.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.MenuBahan;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

import java.util.List;

public class KelolaMenuViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;

    public KelolaMenuViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
    }

    public LiveData<List<Menu>> getAllMenu() {
        return repository.getMenu();
    }

    public LiveData<List<Bahan>> getAllBahan() {
        return repository.getBahan();
    }

    public LiveData<List<MenuBahan>> getResepForMenu(long menuId) {
        return repository.getResepByMenu(menuId);
    }

    public void simpanMenu(Menu menu, List<MenuBahan> resep) {
        repository.simpanMenuDenganResep(menu, resep);
    }

    public void hapusMenu(Menu menu) {
        repository.hapusMenu(menu);
    }
}

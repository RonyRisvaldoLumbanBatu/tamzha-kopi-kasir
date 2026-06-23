package com.tamzhakopi.kasir.ui.kelola.menu;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

public class KelolaMenuFragment extends Fragment {

    private TamzhaRepository repository;
    private MenuAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TamzhaRepository(requireContext());

        // Setup kembali
        view.findViewById(R.id.btn_kembali).setOnClickListener(v -> 
                Navigation.findNavController(v).navigateUp());

        // Setup RecyclerView
        RecyclerView rvMenu = view.findViewById(R.id.rv_menu);
        rvMenu.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MenuAdapter(this::navigateKeFormMenu);
        rvMenu.setAdapter(adapter);

        // Load data
        repository.getMenu().observe(getViewLifecycleOwner(), list -> {
            adapter.setList(list);
        });

        // Setup Pencarian
        EditText etCari = view.findViewById(R.id.et_cari_menu);
        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Tombol Tambah Menu
        view.findViewById(R.id.btn_tambah_menu).setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putLong("menuId", -1L);
            Navigation.findNavController(v).navigate(R.id.action_kelolaMenu_to_tambahMenu, args);
        });
    }

    private void navigateKeFormMenu(Menu menu) {
        Bundle args = new Bundle();
        args.putLong("menuId", menu.id);
        View view = getView();
        if (view != null) {
            Navigation.findNavController(view).navigate(R.id.action_kelolaMenu_to_tambahMenu, args);
        }
    }
}

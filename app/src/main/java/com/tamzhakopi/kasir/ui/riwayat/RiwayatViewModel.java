package com.tamzhakopi.kasir.ui.riwayat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.List;

public class RiwayatViewModel extends AndroidViewModel {
    private final TamzhaRepository repository;
    private final LiveData<List<TransaksiWithCount>> riwayat;

    public RiwayatViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
        // Tampilkan transaksi HARI INI agar cocok dengan label "Total hari ini" & filter.
        long[] hariIni = DateUtil.rentangHariIni();
        riwayat = repository.getRiwayatBetweenWithCount(hariIni[0], hariIni[1]);
    }

    public LiveData<List<TransaksiWithCount>> getRiwayat() {
        return riwayat;
    }
}

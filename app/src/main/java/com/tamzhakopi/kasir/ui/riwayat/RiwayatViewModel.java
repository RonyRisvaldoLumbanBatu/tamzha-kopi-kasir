package com.tamzhakopi.kasir.ui.riwayat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.List;

public class RiwayatViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;
    /** Rentang waktu aktif [awal, akhir] epoch millis; bisa diganti lewat dropdown. */
    private final MutableLiveData<long[]> rentang = new MutableLiveData<>();
    private final LiveData<List<TransaksiWithCount>> riwayat;

    public RiwayatViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
        riwayat = Transformations.switchMap(rentang,
                r -> repository.getRiwayatBetweenWithCount(r[0], r[1]));
        // Default: hari ini.
        rentang.setValue(DateUtil.rentangHariIni());
    }

    public LiveData<List<TransaksiWithCount>> getRiwayat() {
        return riwayat;
    }

    /** Ganti periode tampilan riwayat (mis. dari dropdown "Hari ini"). */
    public void setRentang(long[] rentangBaru) {
        rentang.setValue(rentangBaru);
    }
}

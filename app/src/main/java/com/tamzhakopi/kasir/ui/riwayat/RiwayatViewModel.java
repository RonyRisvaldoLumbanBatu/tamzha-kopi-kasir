package com.tamzhakopi.kasir.ui.riwayat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RiwayatViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;
    /** Rentang waktu aktif [awal, akhir] epoch millis; bisa diganti lewat dropdown. */
    private final MutableLiveData<long[]> rentang = new MutableLiveData<>();
    private final LiveData<List<RiwayatItem>> riwayat;

    public RiwayatViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
        riwayat = Transformations.switchMap(rentang, r -> gabungkan(
                repository.getRiwayatBetweenWithCount(r[0], r[1]),
                repository.getPengeluaranBetween(r[0], r[1])));
        // Default: hari ini.
        rentang.setValue(DateUtil.rentangHariIni());
    }

    public LiveData<List<RiwayatItem>> getRiwayat() {
        return riwayat;
    }

    /** Ganti periode tampilan riwayat (mis. dari dropdown "Hari ini"). */
    public void setRentang(long[] rentangBaru) {
        rentang.setValue(rentangBaru);
    }

    /** Gabung dua sumber (penjualan + pengeluaran) jadi satu daftar terurut terbaru dulu. */
    private static LiveData<List<RiwayatItem>> gabungkan(
            LiveData<List<TransaksiWithCount>> penjualanSrc,
            LiveData<List<Pengeluaran>> pengeluaranSrc) {
        MediatorLiveData<List<RiwayatItem>> hasil = new MediatorLiveData<>();
        Sumber sumber = new Sumber();
        hasil.addSource(penjualanSrc, list -> {
            sumber.penjualan = (list != null) ? list : new ArrayList<>();
            hasil.setValue(sumber.gabung());
        });
        hasil.addSource(pengeluaranSrc, list -> {
            sumber.pengeluaran = (list != null) ? list : new ArrayList<>();
            hasil.setValue(sumber.gabung());
        });
        return hasil;
    }

    /** Penampung sementara kedua sumber agar bisa di-merge tiap salah satu berubah. */
    private static final class Sumber {
        List<TransaksiWithCount> penjualan = new ArrayList<>();
        List<Pengeluaran> pengeluaran = new ArrayList<>();

        List<RiwayatItem> gabung() {
            List<RiwayatItem> out = new ArrayList<>(penjualan.size() + pengeluaran.size());
            for (TransaksiWithCount t : penjualan) out.add(RiwayatItem.dariPenjualan(t));
            for (Pengeluaran p : pengeluaran) out.add(RiwayatItem.dariPengeluaran(p));
            Collections.sort(out, (a, b) -> Long.compare(b.tanggal, a.tanggal));
            return out;
        }
    }
}

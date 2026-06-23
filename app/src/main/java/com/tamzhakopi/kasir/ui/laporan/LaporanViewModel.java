package com.tamzhakopi.kasir.ui.laporan;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LaporanViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;
    private final MutableLiveData<String> periode = new MutableLiveData<>();
    private final MediatorLiveData<Integer> totalMasuk = new MediatorLiveData<>();
    private final MediatorLiveData<Integer> totalKeluar = new MediatorLiveData<>();
    private final MediatorLiveData<List<LaporanItem>> rincian = new MediatorLiveData<>();

    private LiveData<Integer> liveTotalMasuk;
    private LiveData<Integer> liveTotalKeluar;
    private LiveData<List<Transaksi>> liveTransaksiList;
    private LiveData<List<Pengeluaran>> livePengeluaranList;

    public LaporanViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
        // Default periode: Bulan ini
        updatePeriode("Bulan ini");
    }

    public LiveData<String> getPeriode() {
        return periode;
    }

    public LiveData<Integer> getTotalMasuk() {
        return totalMasuk;
    }

    public LiveData<Integer> getTotalKeluar() {
        return totalKeluar;
    }

    public LiveData<List<LaporanItem>> getRincian() {
        return rincian;
    }

    public void updatePeriode(String namaPeriode) {
        periode.setValue(namaPeriode);
        long[] range;
        if ("Hari ini".equals(namaPeriode)) {
            range = DateUtil.rentangHariIni();
        } else if ("Minggu ini".equals(namaPeriode)) {
            range = DateUtil.rentangMingguIni();
        } else {
            range = DateUtil.rentangBulanIni();
        }

        long dari = range[0];
        long sampai = range[1];

        // Hapus source LiveData yang lama agar tidak menumpuk observer
        if (liveTotalMasuk != null) {
            totalMasuk.removeSource(liveTotalMasuk);
        }
        if (liveTotalKeluar != null) {
            totalKeluar.removeSource(liveTotalKeluar);
        }
        if (liveTransaksiList != null) {
            rincian.removeSource(liveTransaksiList);
        }
        if (livePengeluaranList != null) {
            rincian.removeSource(livePengeluaranList);
        }

        // Ambil LiveData baru dari repository
        liveTotalMasuk = repository.totalMasuk(dari, sampai);
        liveTotalKeluar = repository.totalKeluar(dari, sampai);
        liveTransaksiList = repository.getTransaksiBetween(dari, sampai);
        livePengeluaranList = repository.getPengeluaranBetween(dari, sampai);

        // Hubungkan kembali dengan MediatorLiveData
        totalMasuk.addSource(liveTotalMasuk, totalMasuk::setValue);
        totalKeluar.addSource(liveTotalKeluar, totalKeluar::setValue);

        rincian.addSource(liveTransaksiList, txs -> rincian.setValue(combineAndSort(txs, livePengeluaranList.getValue())));
        rincian.addSource(livePengeluaranList, pxs -> rincian.setValue(combineAndSort(liveTransaksiList.getValue(), pxs)));
    }

    /**
     * Menggabungkan transaksi penjualan dan pengeluaran, diurutkan descending berdasarkan tanggal.
     */
    private List<LaporanItem> combineAndSort(List<Transaksi> txs, List<Pengeluaran> pxs) {
        List<LaporanItem> combined = new ArrayList<>();
        if (txs != null) {
            for (Transaksi t : txs) {
                combined.add(new LaporanItem(t.id, t.tanggal, "Penjualan", t.total, true));
            }
        }
        if (pxs != null) {
            for (Pengeluaran p : pxs) {
                String nama;
                if (Pengeluaran.JENIS_BELI_BAHAN.equals(p.jenis)) {
                    nama = "Beli bahan";
                } else {
                    nama = p.keterangan;
                }
                combined.add(new LaporanItem(p.id, p.tanggal, nama, p.jumlah, false));
            }
        }
        // Urutkan berdasarkan tanggal DESC (terbaru di atas)
        Collections.sort(combined, (a, b) -> Long.compare(b.tanggal, a.tanggal));
        return combined;
    }
}

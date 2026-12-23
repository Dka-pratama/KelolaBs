package com.example.kelolabs.domain.usecase

data class KontribusiStok(
    val detailSetoranId: Long,
    val nasabahId: Long,
    val sisaBeratGram: Long
)

data class AlokasiBerat(
    val detailSetoranId: Long,
    val nasabahId: Long,
    val beratGram: Long,
    val nilaiRupiah: Long
)

object AlokasiProporsional {

    fun hitung(
        kontribusi: List<KontribusiStok>,
        beratDijualGram: Long,
        hargaPerKg: Long
    ): List<AlokasiBerat> {
        require(beratDijualGram > 0) { "Berat jual harus lebih dari 0 gram" }
        require(hargaPerKg > 0) { "Harga jual harus lebih dari 0" }

        val aktif = kontribusi.filter { it.sisaBeratGram > 0 }
        val totalSisa = aktif.sumOf { it.sisaBeratGram }
        require(beratDijualGram <= totalSisa) { "Stok kategori tidak mencukupi" }

        val totalRupiah = beratDijualGram * hargaPerKg / 1000L
        val perNasabah = aktif.groupBy { it.nasabahId }
            .toList()
            .sortedBy { it.first }

        val beratNasabah = bagiProporsional(
            beratDijualGram,
            perNasabah.map { (_, rows) -> rows.sumOf { it.sisaBeratGram } },
            perNasabah.map { it.first }
        )
        val rupiahNasabah = bagiProporsional(
            totalRupiah,
            perNasabah.map { (_, rows) -> rows.sumOf { it.sisaBeratGram } },
            perNasabah.map { it.first }
        )

        val hasil = mutableListOf<AlokasiBerat>()
        perNasabah.forEachIndexed { indeksNasabah, (nasabahId, rows) ->
            val baris = rows.sortedBy { it.detailSetoranId }
            val bobot = baris.map { it.sisaBeratGram }
            val ids = baris.map { it.detailSetoranId }
            val beratPerBaris = bagiProporsional(beratNasabah[indeksNasabah], bobot, ids)
            val rupiahPerBaris = bagiProporsional(rupiahNasabah[indeksNasabah], bobot, ids)

            baris.forEachIndexed { indeksBaris, row ->
                hasil += AlokasiBerat(
                    detailSetoranId = row.detailSetoranId,
                    nasabahId = nasabahId,
                    beratGram = beratPerBaris[indeksBaris],
                    nilaiRupiah = rupiahPerBaris[indeksBaris]
                )
            }
        }
        return hasil.sortedBy { it.detailSetoranId }
    }

    // Largest remainder: pembulatan deterministik, total hasil selalu persis `nilai`.
    private fun bagiProporsional(nilai: Long, bobot: List<Long>, ids: List<Long>): List<Long> {
        val totalBobot = bobot.sum()
        if (totalBobot <= 0) return List(bobot.size) { 0L }

        val hasil = MutableList(bobot.size) { 0L }
        val sisa = MutableList(bobot.size) { 0L }
        bobot.forEachIndexed { i, b ->
            val pembilang = nilai * b
            hasil[i] = pembilang / totalBobot
            sisa[i] = pembilang % totalBobot
        }

        var sisaDibagikan = nilai - hasil.sum()
        val urutan = bobot.indices.sortedWith(compareByDescending<Int> { sisa[it] }.thenBy { ids[it] })
        var indeks = 0
        while (sisaDibagikan > 0) {
            hasil[urutan[indeks % urutan.size]]++
            sisaDibagikan--
            indeks++
        }
        return hasil
    }
}

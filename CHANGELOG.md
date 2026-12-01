# v1.9.1 — Otomatik Güncelleme Kontrolü Düzeltmesi

## 🔄 Güncelleme
- Kontrol artık yalnızca ilk açılışta değil, **uygulama her öne geldiğinde (ON_RESUME)** yapılıyor
- Kontrol önbelleği **6 saatten 15 dakikaya** indirildi
- **Ana sayfaya 🔄 Güncelleme Kontrol Et** düğmesi eklendi (İstatistikler’deki düğme de duruyor)
- Yeni sürüm çıktığında uygulama arka plandan dönünce otomatik kontrol eder

## ⚠️ Not
- v1.9.0 ve öncesi sürümlerde 6 saatlik önbellek vardı; bu yüzden yeni sürüm gecikebilir.
- **Şimdi güncellemek için:** İstatistikler → Güncelleme Kontrol Et
- v1.7.0’dan eski bir sürümdeysen otomatik güncelleme yoktur; APK’yı elle kurman gerekir.
- Sürüm 1.9.1 (versionCode 25)

---

# v1.9.0 — Günlük Quiz GitHub Pages'te

## 🌐 Uzak kaynak
- Günlük quiz soruları artık **GitHub Pages** üzerinden çekiliyor: `docs/daily_quiz.json`
- Uygulama açılışta veriyi çeker, cihazda `daily_quiz.json` olarak önbelleğe alır
- İnternet yoksa **son önbellek**, o da yoksa **APK içindeki yedek** kullanılır
- Uzak veri, APK içindeki aylarla birleştirilir; yeni aylar APK güncellemeden eklenebilir

## 🐞 Düzeltmeler
- “Kullanılan soru” filtresindeki `|| true` hatası kaldırıldı; ay içinde görülen sorular tekrar seçilmiyor
- Havuz boşken boş ekran yerine **yükleniyor / soru bulunamadı / tekrar dene** durumları gösteriliyor
- Sorular başladıktan sonra sabitleniyor; arka plan güncellemesi oturumu bozmuyor

## 🛠️ Bakım
- `docs/index.html`: GitHub Pages tanıtım sayfası
- `tools/build_daily_quiz.py`: `content.json` → `docs/daily_quiz.json` üretici
- 6 yeni test (payload ayrıştırma + soru seçimi), toplam **53 test**
- Sürüm 1.9.0 (versionCode 24)

---

# v1.8.1 — Günlük Quiz Havuzu (Aralık 2026 & Ocak 2027)

## 📅 İçerik
- `content.json` içindeki `dailyQuiz` havuzuna **2026-12** ve **2027-01** anahtarları eklendi
- Her iki ay için mevcut **120 soru** kullanılıyor (kod/quiz mekaniği değişmedi)
- İçerik sürümü `_version` 16 → **17**

## ⚠️ Not
- Bu düzeltme yalnızca içerik dosyasındadır; günlük quiz ekranı ve seçim mantığı değiştirilmedi.
- **Şubat 2027** ve sonrası için yeni ay anahtarı eklenmesi gerekir.
- Sürüm 1.8.1 (versionCode 23)

---

# v1.8.0 — Strateji & Karakter

## 🎯 Ayın hedefi
- Başlangıçta 3 hedeften biri seçilir: **Borçsuz Ay**, **Acil Fon (25.000 TL)**, **Yatırımcı (15.000 TL portföy)**
- Oyun boyunca hedef ilerleme çubuğu ve durum metni
- Hedefi tutturan oyuncuya ay sonunda **+100 XP**

## ⏳ Gecikmeli sonuçlar
- Kartla ödeme, taksit, kredi ve vergi kaçırma gibi seçimler 5-10 gün sonra geri dönüyor
- Örnekler: kart faizi, telefon taksiti, vergi cezası, sigortasız hasar, kurs tamamlama, gecikmeli prim
- Bekleyen sonuç sayısı ve en yakın gün oyun ekranında gösteriliyor

## 🧑‍🤝‍🧑 Karakterler ve ilişki puanı
- **Necmi Bey** (ev sahibi), **Patron**, **Deniz** (arkadaş) için 0-100 ilişki puanı
- Kira, mesai, terfi, borç verme gibi kararlar ilişkileri değiştiriyor
- İlişkiye bağlı yeni olaylar: Necmi Bey'in teklifi, patron baskısı, Deniz'in geri dönüşü

## ⚖️ İkilemler
- 12 yeni senaryo: zam/zaman, uzak ev, peşin/taksit, sigorta/nakit, kurs/tatil, kripto/acil fon, iş/sağlık, kefillik, vergi şeffaflığı, borç/yatırım, konfor/tasarruf, bugün/yarın

## 🏅 Meta
- **Final koleksiyonu**: 7 finalin kaçını gördüğün kalıcı olarak kaydedilir
- Toplam **70+ senaryo**

## 🧪 Teknik
- 37 oyun + 8 güncelleme + 2 XP testi = **47 test**
- Sürüm 1.8.0 (versionCode 22)

> v1.7.0 kullananlar bu sürümü artık **uygulama içindeki güncelleme** ile kurabilir.

---

# v1.7.0 — Uygulama İçi Güncelleme

## 🔄 Güncelleme mekanizması
- Açılışta **GitHub Releases** kontrolü (`/releases/latest`)
- Yeni sürüm varsa sürüm notları + **“İndir ve Kur”**
- APK uygulama önbelleğine indirilir, FileProvider ile kurulum ekranı açılır
- Android 8+ “bilinmeyen uygulamaları yükleme” izni yönlendirmesi
- **İstatistikler → Güncelleme Kontrol Et** ile manuel kontrol
- “Bu sürümü atla” seçeneği ve 6 saatlik kontrol önbelleği
- `REQUEST_INSTALL_PACKAGES` izni + FileProvider yapılandırması

## 🧪 Teknik
- Sürüm karşılaştırma ve GitHub yanıtı ayrıştırma için birim testleri (8 test)
- Toplam 42 test
- Sürüm 1.7.0 (versionCode 21)

> Not: İlk kurulum elle yapılır; sonraki sürümler uygulama içinden güncellenebilir. Tüm sürümler aynı imza (debug) ile üretilmelidir.

---

# v1.6.2 — Senaryo Çeşitliliği & Hafta Özeti Düzeni

## 🎲 Senaryolar
- **26 genel senaryo** eklendi (abonelik tuzağı, beklenmedik fatura, ikinci el, banka promosyonu, phishing SMS, tatil, check-up, zam pazarlığı, vergi, araç masrafı, yılbaşı, acil tamir, yatırım fırsatı, aile ziyareti, banka masrafı, internet arızası, elden satış, kurs, komşu yardımı, abonelik denetimi…)
- Toplam **30 hikâye günü + 26 genel senaryo**; her oyunda farklı bir akış
- Hikâye günleri (kira, dolandırıcılık, kredi, final) ilk oyunda korunur
- **Aynı oyunda tekrar yok**: görülen senaryolar bir daha seçilmez
- **Aynı gün içinde tekrar yok**: görülen senaryolar günlük olarak kaydedilir, yeni oyunda atlanır (havuz yetene kadar)

## 🎨 Düzeltmeler
- Hafta/periyot özeti ekranındaki hizalama düzeltildi: eşit genişlikte özet sütunları, sabit “Gün / Olay / Hedef” sütunları, taşan başlıklar için ellipsis
- Sürüm 1.6.2 (versionCode 20)

---

# v1.6.1 — Seviye Detayı & Liderlik Düzeni

## ✨ Yeni
- Üstteki **seviye barına dokununca** seviye tablosu, XP ilerlemesi, sonraki seviyeye kalan XP, gün serisi ve XP kaynakları açılıyor
- Seviye barında tıklanabilirlik göstergesi (`›`)

## 🎨 Düzeltmeler
- **Liderlik ekranı yeniden düzenlendi**: sabit sütunlar (# / Oyuncu / XP-Puan), hizalı satırlar, taşan isimler için ellipsis
- Liderlikteki gereksiz XP kartı kaldırıldı (üstteki seviye barı ile tekrar ediyordu)
- Yerel/Global geçişi seçilebilir çiplere dönüştürüldü
- Boş durum ve yükleniyor göstergesi düzeltildi
- Sürüm 1.6.1 (versionCode 19)

---

# v1.6.0 — Ritim & Canlı Ekonomi

## 🎯 Ödül döngüsü
- **Bölüm başına XP**: her karar +5 XP, günün hedefi +10, 3’lü seri +15, rozet +20
- **Günün hedefi**: her bölümde en az bir seçenekle tutturulabilen mikro hedef
- **Oyun içi rozetler**: İlk Yatırım, Tetikte, Acil Fon, Bilgi Avcısı, Borçsuz, Sigortalı, Seri Karar
- **Periyot özetleri**: 10. ve 20. günde özet ekranı + 25 XP bonusu
- XP çubuğu artık oyun sırasında anında güncelleniyor

## 📈 Canlı ekonomi
- **Günlük portföy değeri**: yatırım tercihine göre (altın/döviz/borsa/kripto) her gün değişir
- **Haftalık kart faizi**: 7/14/21/28. günlerde borca %1,2 faiz işler
- **Rastgele ara olaylar**: prim, ceza, ikinci el satışı, beklenmedik masraf
- Piyasa şeridine borsa endeksi eklendi

## 🎭 Sonuçlar
- **Çoklu final**: Borç Sarmalı, Pahalı Bir Ders, Yatırımcı, Kariyer Basamağı, Sağlam Temel, Dengeli Hayat, Yolun Başı
- Ay sonu ekranında final hikâyesi, toplam XP, hedef ve rozet özeti

## ⚡ Tempo
- **Hızlı mod**: kısa metin, gizlenebilir ekonomi notu ve otomatik geçiş (duraklatılabilir)
- Seçimlerde tık sesi ve haptik geri bildirim
- Stat barları animasyonlu

## 🧪 Teknik
- 28 birim testi (hedef, rozet, faiz, portföy, final, XP)
- Sürüm 1.6.0 (versionCode 18)

---

# v1.5.0 — 30 Gün: İlk Maaş (Oyun baştan yazıldı)

## 🎮 Yeni Oyun Modu
- **Oyun sekmesi sıfırdan yazıldı**: 30 bölümlük hikâye/olay akışı (Türkiye, yeni mezun, ilk maaş ayı)
- Her bölümde **2-4 seçim**; seçimler Nakit, Kart Borcu, Yatırım, Bilgi, Refah ve Risk göstergelerini değiştirir
- **Bilgi ve nakit eşiğiyle açılan seçenekler** (ör. kira pazarlığı, resmi kayıt sorgulama)
- **Dallanan olaylar**: borsa geçmişi, taşınma, kira pazarlığı sonraki bölümleri etkiler
- **Ay sonu**: 100 üzerinden puan, arketip, bilanço, yatırım getirisi, karar günlüğü
- **Otomatik kayıt ve devam etme**
- Liderlik tablosu, XP, ses ve rozet entegrasyonu korundu

## 🧹 Teknik
- Eski 30 günlük bütçe simülasyonu `legacy/old-budget-game/` altına arşivlendi (derlemeye dahil değil)
- Yeni hikâye motoru: `data/story/` (model, içerik, motor, ViewModel)
- Yeni arayüz: `ui/screens/story/` (giriş, oyun, günlük, sonuç)
- Yeni birim testleri: `StoryEngineTest`
- Sürüm 1.5.0 (versionCode 17)

---

# v1.4.0 — XP Sistemi, Ses & İstatistik

## 🚀 Yeni Özellikler
- **XP (Deneyim Puanı) Sistemi**: İçerik okuma, quiz çözme, oyun oynama gibi her aktivite XP kazandırıyor. Seviye atladıkça ünvanlar açılıyor.
- **XP Tabanlı Liderlik**: Liderlik tablosu artık XP'ye göre sıralanıyor, seviye ve ünvan bilgisi gösteriliyor.
- **İstatistik Ekranı 📊**: Kategori bazlı ilerleme, rozetler, okuma/quiz/simülasyon oranları.
- **Ses Efektleri 🔔**: Doğru/yanlış cevap, level atlama ve rozet kazanma sesleri.
- **Animasyonlar ✨**: Bitiş ekranında akıcı giriş, quiz geçişlerinde yumuşak animasyon.

## 📚 İçerik
- 13 finansal okuryazarlık kategorisine **135 yeni soru** eklendi (her kategori 10+ soru)
- Günlük quiz havuzu 120 soru

## ⚙️ Teknik
- kotlinx.serialization ile güvenilir leaderboard verisi
- Dinamik içerik güncelleme (`_version 16`)
- 30 adet unit test (Engine)
- Ses yönetimi için SoundPool entegrasyonu

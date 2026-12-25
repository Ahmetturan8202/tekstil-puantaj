# Tekstil Puantaj — Firebase Cloud Functions Kurulumu

Bu klasör, `notifications/{id}` koleksiyonuna yeni bir kayıt eklendiğinde ilgili **Patron** cihazına yüksek öncelikli **FCM anlık bildirimi** gönderen Firebase Cloud Functions v2 (Node 20) servisini içerir. Geçersiz veya süresi dolmuş cihaz token'ları otomatik olarak `users/{targetUid}` dokümanından silinir.

## Gereksinimler
- Node.js **20**
- Firebase CLI (`npm install -g firebase-tools`)
- Firebase projenizin **Blaze** (kullandıkça öde) planında olması

## Dağıtım (Deploy) Adımları

1. Firebase hesabınızla giriş yapın:
   ```bash
   firebase login
   ```

2. Projenizi seçin (ilk kurulumsa):
   ```bash
   firebase use <FIREBASE_PROJECT_ID>
   ```

3. Bağımlılıkları yükleyin:
   ```bash
   cd functions
   npm install
   cd ..
   ```

4. Cloud Function'ı yayınlayın:
   ```bash
   firebase deploy --only functions
   ```

5. Firestore güvenlik kurallarını da yayınlamak isterseniz:
   ```bash
   firebase deploy --only firestore:rules
   ```

6. Canlı logları izlemek için:
   ```bash
   firebase functions:log
   ```

## Yedek Mekanizma
Cloud Function henüz dağıtılmamış olsa bile, Patron uygulaması açıkken kendi `notifications` (`targetUid == uid`, `read == false`) kayıtlarını gerçek zamanlı dinleyerek yerel bildirim gösterir ve Bildirim Merkezi'nde listeler.

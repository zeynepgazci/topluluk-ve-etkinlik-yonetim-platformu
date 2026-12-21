/*
 * ÖZEL EXCEPTION SINIFI
 *
 * Kurallara aykırı (hatalı) işlemler için kullanılan genel exception sınıfıdır.
 * Örnekler:
 * - Zaten üye olunan topluluğa tekrar katılmak
 * - Üye olunmayan topluluktan ayrılmak
 * - İptal edilmiş etkinliğe kayıt olmak
 * - Yöneticinin başka topluluğun etkinliğini yönetmeye çalışması
 * - Hatalı şifre ile giriş yapmak
 */
public class InvalidOperationException extends Exception {

    // Parametreli constructor: Hata mesajını üst sınıfa (Exception) iletir.
    public InvalidOperationException(String message) {
        super(message);
    }
}

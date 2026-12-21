/*
 * ÖZEL EXCEPTION SINIFI
 *
 * Girilen e-posta adresine sahip bir kullanıcı sistemde bulunamadığında fırlatılır.
 * Özellikle giriş (login) işleminde kullanılır.
 */
public class UserNotFoundException extends Exception {

    // Parametreli constructor: Hata mesajını üst sınıf Exception'a super ile gönderiyoruz.
    public UserNotFoundException(String email) {
        super("'" + email + "' e-posta adresine sahip kullanıcı bulunamadı!");
    }
}

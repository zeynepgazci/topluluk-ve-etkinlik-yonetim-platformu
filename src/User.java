/*
 * User sınıfı sistemdeki tüm kullanıcıların (öğrenci ve topluluk yöneticisi) ortak özelliklerini tutar.
 *
 * Bu sınıf ABSTRACT olarak tanımlandı. Çünkü sistemde "sadece kullanıcı" diye bir kişi yoktur;
 * her kullanıcı ya öğrencidir ya da topluluk yöneticisidir. Bu yüzden User sınıfından doğrudan
 * nesne oluşturulmasını engelliyoruz (new User(...) yazılamaz).
 */
public abstract class User {

    // static sayaç: her yeni kullanıcıya otomatik ve benzersiz bir id vermek için kullanılır.
    // static olduğu için tüm User nesneleri bu tek değişkeni ortak kullanır.
    private static int nextId = 1;

    // ENCAPSULATION: Alanlar private tanımlandı. Böylece dışarıdan doğrudan değiştirilemezler,
    // sadece getter/setter metotları üzerinden kontrollü şekilde erişilebilirler.
    private int id;
    private String name;
    private String email;
    private String password;

    // CONSTRUCTOR: Parametreli constructor. Alt sınıflar (Student, CommunityManager)
    // bu constructor'ı super(...) ile çağırarak ortak alanları burada doldurur.
    public User(String name, String email, String password) {
        this.id = nextId++;
        this.name = name;
        // E-postayı küçük harfe çeviriyoruz ki "Ali@..." ile "ali@..." aynı kabul edilsin.
        this.email = email.toLowerCase();
        this.password = password;
    }

    // ABSTRACT METOT: Her alt sınıf kendi rol adını döndürmek ZORUNDADIR.
    // Gövdesi yok, çünkü rol bilgisi alt sınıfa göre değişir.
    public abstract String getRole();

    // ABSTRACT METOT: Her kullanıcı türü profil bilgisini farklı şekilde gösterir.
    // Öğrenci bölümünü ve öğrenci numarasını, yönetici ise yönettiği topluluğu gösterir.
    public abstract void displayInfo();

    // Giriş sırasında girilen şifrenin doğru olup olmadığını kontrol eder.
    // Şifreyi dışarıya getter ile vermek yerine sadece karşılaştırma yapıyoruz (güvenlik / encapsulation).
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    // Şifre değiştirme metodu. Kısa şifreleri kabul etmiyoruz.
    public void changePassword(String oldPassword, String newPassword) throws InvalidOperationException {
        if (!checkPassword(oldPassword)) {
            throw new InvalidOperationException("Eski şifre hatalı!");
        }
        if (newPassword.length() < 4) {
            throw new InvalidOperationException("Yeni şifre en az 4 karakter olmalıdır!");
        }
        this.password = newPassword;
    }

    // PROTECTED METOT: Sadece bu sınıf ve alt sınıflar (Student, CommunityManager) kullanabilir.
    // Alt sınıflar displayInfo() içinde ortak bilgileri tekrar yazmamak için bu metodu çağırır.
    // Dışarıdan (örneğin Main sınıfından) çağrılmasına gerek olmadığı için public yapmadık.
    protected void printBasicInfo() {
        System.out.println("ID       : " + id);
        System.out.println("Ad Soyad : " + name);
        System.out.println("E-posta  : " + email);
        System.out.println("Rol      : " + getRole());
    }

    // GETTER metotları: private alanları okumak için kullanılır.
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    // SETTER: İsim boş girilirse değiştirmiyoruz, böylece hatalı veri girişi engellenir.
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    // OVERRIDING: Object sınıfındaki toString() metodunu eziyoruz.
    // Böylece bir kullanıcı yazdırıldığında anlamlı bir metin görünür.
    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}

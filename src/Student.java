import java.util.ArrayList;

/*
 * Student sınıfı sistemdeki öğrencileri temsil eder.
 *
 * INHERITANCE (KALITIM): Bu sınıf User sınıfından kalıtım alır ("extends User").
 * Böylece id, ad, e-posta ve şifre gibi ortak alanları tekrar yazmadan kullanabilir.
 * Öğrenciye özel alanlar (öğrenci no, bölüm, katıldığı topluluklar, etkinlik kayıtları) burada eklenir.
 */
public class Student extends User {

    // Öğrenciye özel alanlar. Encapsulation için hepsi private.
    private String studentNumber;
    private String department;

    // Öğrencinin üye olduğu toplulukları tutan liste.
    private ArrayList<Community> joinedCommunities;

    // Öğrencinin etkinlik kayıtlarını tutan liste.
    private ArrayList<EventRegistration> registrations;

    // CONSTRUCTOR OVERLOADING (1. constructor):
    // Bölüm bilgisi verilmezse bu constructor çalışır.
    // this(...) ile diğer constructor'ı çağırıp bölüme varsayılan değer veriyoruz.
    // Böylece aynı kodu iki kere yazmamış oluyoruz.
    public Student(String name, String email, String password, String studentNumber) {
        this(name, email, password, studentNumber, "Belirtilmedi");
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Tüm bilgilerle öğrenci oluşturur.
    public Student(String name, String email, String password, String studentNumber, String department) {
        // SUPER KULLANIMI: Üst sınıf olan User'ın constructor'ını çağırıyoruz.
        // Ortak alanların (ad, e-posta, şifre) atamasını User sınıfı yapıyor.
        // super(...) çağrısı constructor'ın ilk satırında olmak zorundadır.
        super(name, email, password);
        this.studentNumber = studentNumber;
        this.department = department;
        this.joinedCommunities = new ArrayList<>();
        this.registrations = new ArrayList<>();
    }

    // OVERRIDING: User sınıfındaki abstract getRole() metodunu burada dolduruyoruz.
    @Override
    public String getRole() {
        return "Öğrenci";
    }

    // OVERRIDING: User sınıfındaki abstract displayInfo() metodunu öğrenciye göre yazıyoruz.
    @Override
    public void displayInfo() {
        System.out.println("------ ÖĞRENCİ PROFİLİ ------");
        // Üst sınıftaki protected metodu kullanarak ortak bilgileri yazdırıyoruz.
        printBasicInfo();
        System.out.println("Öğrenci No: " + studentNumber);
        System.out.println("Bölüm     : " + department);
        System.out.println("Üye olunan topluluk sayısı: " + joinedCommunities.size());
        System.out.println("Aktif etkinlik kaydı sayısı: " + getActiveRegistrationCount());
    }

    // Öğrencinin üye olduğu topluluk listesine ekleme yapar.
    // Bu metot Community sınıfı tarafından çağrılır; iki taraftaki listeler birlikte güncel kalır.
    public void addCommunity(Community community) {
        if (!joinedCommunities.contains(community)) {
            joinedCommunities.add(community);
        }
    }

    // Öğrenci topluluktan ayrıldığında listeden çıkarılır.
    public void removeCommunity(Community community) {
        joinedCommunities.remove(community);
    }

    // Etkinlik kaydı oluşturulduğunda öğrencinin kendi listesine de eklenir.
    public void addRegistration(EventRegistration registration) {
        registrations.add(registration);
    }

    // Öğrenci kaydını iptal ettiğinde kayıt listeden silinir.
    public void removeRegistration(EventRegistration registration) {
        registrations.remove(registration);
    }

    // İptal edilmemiş etkinliklere ait kayıtların sayısını döndürür.
    public int getActiveRegistrationCount() {
        int count = 0;
        for (EventRegistration registration : registrations) {
            if (registration.isActive()) {
                count++;
            }
        }
        return count;
    }

    // METHOD OVERLOADING (1. versiyon): Parametresiz versiyon tüm kayıtları gösterir.
    // Aslında işi aşağıdaki parametreli versiyona devrediyoruz (kod tekrarını önlemek için).
    public void displayRegistrations() {
        displayRegistrations(false);
    }

    // METHOD OVERLOADING (2. versiyon): Aynı isimli metot, farklı parametre (boolean) alıyor.
    // onlyActive true ise iptal edilen etkinlikler listelenmez.
    public void displayRegistrations(boolean onlyActive) {
        System.out.println("------ KAYITLI OLDUĞUNUZ ETKİNLİKLER ------");
        int shownCount = 0;
        for (EventRegistration registration : registrations) {
            if (onlyActive && !registration.isActive()) {
                continue;
            }
            System.out.println(registration);
            shownCount++;
        }
        if (shownCount == 0) {
            System.out.println("Gösterilecek etkinlik kaydı bulunmuyor.");
        }
    }

    // Öğrencinin üye olduğu toplulukları ekrana yazar.
    public void displayJoinedCommunities() {
        System.out.println("------ ÜYE OLDUĞUNUZ TOPLULUKLAR ------");
        if (joinedCommunities.isEmpty()) {
            System.out.println("Henüz hiçbir topluluğa üye değilsiniz.");
            return;
        }
        for (Community community : joinedCommunities) {
            System.out.println(community);
        }
    }

    // GETTER metotları
    public String getStudentNumber() {
        return studentNumber;
    }

    public String getDepartment() {
        return department;
    }

    // Listeyi doğrudan vermek yerine kopyasını döndürüyoruz.
    // Böylece dışarıdaki bir sınıf öğrencinin listesini izinsiz değiştiremez (encapsulation).
    public ArrayList<Community> getJoinedCommunities() {
        return new ArrayList<>(joinedCommunities);
    }

    public ArrayList<EventRegistration> getRegistrations() {
        return new ArrayList<>(registrations);
    }
}

/*
 * CommunityManager sınıfı bir topluluğu yöneten kişiyi (örneğin topluluk başkanını) temsil eder.
 *
 * INHERITANCE (KALITIM): Bu sınıf da User sınıfından türetilmiştir.
 * Projedeki 2. kalıtım ilişkisi budur (1. kalıtım: Student extends User).
 * Yönetici, etkinlik oluşturma ve kendi topluluğunun etkinliklerini yönetme yetkisine sahiptir.
 */
public class CommunityManager extends User {

    // Yöneticinin topluluktaki unvanı (Başkan, Başkan Yardımcısı vb.)
    private String title;

    // Yöneticinin sorumlu olduğu topluluk. Her yönetici bir topluluğu yönetir.
    private Community managedCommunity;

    // CONSTRUCTOR OVERLOADING (1. constructor): Unvan verilmezse varsayılan unvan atanır.
    public CommunityManager(String name, String email, String password) {
        this(name, email, password, "Topluluk Başkanı");
    }

    // CONSTRUCTOR OVERLOADING (2. constructor): Unvan da parametre olarak alınır.
    public CommunityManager(String name, String email, String password, String title) {
        // SUPER KULLANIMI: Ortak kullanıcı bilgilerini User sınıfının constructor'ı dolduruyor.
        super(name, email, password);
        this.title = title;
        // Topluluk henüz atanmadı, topluluk oluşturulunca setManagedCommunity ile atanacak.
        this.managedCommunity = null;
    }

    // OVERRIDING: Abstract getRole() metodunun yöneticiye özel hali.
    @Override
    public String getRole() {
        return "Topluluk Yöneticisi";
    }

    // OVERRIDING: Abstract displayInfo() metodunun yöneticiye özel hali.
    @Override
    public void displayInfo() {
        System.out.println("------ YÖNETİCİ PROFİLİ ------");
        printBasicInfo();
        System.out.println("Unvan    : " + title);
        if (managedCommunity != null) {
            System.out.println("Topluluk : " + managedCommunity.getName());
        } else {
            System.out.println("Topluluk : Henüz atanmadı");
        }
    }

    // Yöneticinin verilen etkinliği yönetme yetkisi olup olmadığını kontrol eder.
    // Bir yönetici SADECE kendi topluluğunun etkinliklerini yönetebilmelidir.
    // Bu yüzden etkinliğin ait olduğu topluluk ile yöneticinin topluluğunu karşılaştırıyoruz.
    public boolean canManage(Event event) {
        return managedCommunity != null && event.getCommunity() == managedCommunity;
    }

    // Yöneticinin bir topluluğu yönetip yönetmediğini kontrol eder.
    public boolean hasCommunity() {
        return managedCommunity != null;
    }

    // GETTER / SETTER metotları
    public String getTitle() {
        return title;
    }

    public Community getManagedCommunity() {
        return managedCommunity;
    }

    public void setManagedCommunity(Community managedCommunity) {
        this.managedCommunity = managedCommunity;
    }
}

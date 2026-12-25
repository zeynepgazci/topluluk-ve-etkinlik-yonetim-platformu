# Sunum Rehberi: Topluluk ve Etkinlik Yönetim Platformu

> **VS Code'da okumak için:** Bu dosya açıkken `Ctrl + Shift + V` (Mac: `Cmd + Shift + V`) tuşlarına basın, dosya biçimlendirilmiş sayfa olarak açılır.
> Kodu ve rehberi yan yana görmek için `Ctrl + K` ardından `V` tuşlarına basın.

## İçindekiler

1. [Genel tanıtım metni](#1-genel-tanıtım-metni)
2. [Yol haritası](#2-yol-haritası)
3. [Bölüm bölüm kod anlatımı](#3-bölüm-bölüm-kod-anlatımı)
4. [Bir işlemin baştan sona akışı](#4-bir-işlemin-baştan-sona-akışı)
5. [Canlı demo senaryosu](#5-canlı-demo-senaryosu)
6. [Hocanın sorabileceği sorular](#6-hocanın-sorabileceği-sorular)
7. [OOP şartları kontrol tablosu](#7-oop-şartları-kontrol-tablosu)
8. [Kapanış ve ipuçları](#8-kapanış-ve-ipuçları)

> Not: Aşağıdaki kodlar dosyalardan alınmış **parçalardır**. Daha kolay okunsun diye bazı yorum satırları çıkarıldı. Tam halleri `src/` klasöründe duruyor.

---

## 1. Genel tanıtım metni

> **Topluluk ve Etkinlik Yönetim Platformu**, üniversitedeki öğrenci topluluklarının etkinliklerini tek bir yerden yönetmek için yazdığımız, konsolda çalışan bir Java uygulamasıdır.
>
> Bugün topluluk etkinlikleri genelde WhatsApp gruplarında ya da panolarda duyuruluyor. Kaç kişinin kayıt olduğu, yer kalıp kalmadığı elle takip ediliyor. Aynı kişi iki kez yazılabiliyor, iptal edilen etkinlikten herkes haberdar olmuyor. Bizim sistemimiz bu kontrolleri kendisi yapıyor.
>
> Sistemde iki tür kullanıcı var:
> - **Öğrenci** kayıt olup giriş yapabiliyor, toplulukları görüp katılabiliyor ya da ayrılabiliyor, etkinliklere kayıt olabiliyor, kaydını iptal edebiliyor, kayıtlı olduğu etkinlikleri görebiliyor ve arama yapabiliyor.
> - **Topluluk yöneticisi** kendi topluluğu için etkinlik oluşturabiliyor, katılımcıları görebiliyor, kontenjanı güncelleyebiliyor ve etkinliği iptal edebiliyor. Başka bir topluluğun etkinliğine dokunamıyor.
>
> Sistem bazı kuralları kendisi uyguluyor: kontenjan dolunca kayıt alınmıyor, aynı öğrenci aynı etkinliğe iki kez kayıt olamıyor, geçmiş tarihe etkinlik açılamıyor. Bu durumlarda kendi yazdığımız exception sınıfları devreye giriyor ve kullanıcı program çökmeden anlaşılır bir hata mesajı görüyor.
>
> Veriler ArrayList'lerde tutuluyor. Projede kalıtım, abstract sınıf, overloading, overriding, constructor, exception, erişim belirleyiciler ve inner class gibi derste gördüğümüz OOP konularının hepsini gerçek bir işlevle kullandık.

---

## 2. Yol haritası

### Sınıflar arasındaki ilişki

```
                    ┌──────────────┐
                    │  User        │  (abstract)
                    │  (ortak)     │
                    └──────┬───────┘
              extends      │      extends
          ┌────────────────┴────────────────┐
   ┌──────▼──────┐                   ┌──────▼──────────┐
   │  Student    │                   │CommunityManager │
   └──────┬──────┘                   └──────┬──────────┘
          │ üye olur                        │ yönetir
          │                         ┌───────▼───────┐
          └────────────────────────►│  Community    │
                                    └───────┬───────┘
                                            │ etkinlikleri var
                                    ┌───────▼───────┐
                                    │  Event        │──► EventDetails (inner class)
                                    └───────┬───────┘
                                            │ kayıtları var
                                    ┌───────▼───────────┐
   Student ◄────────────────────────│ EventRegistration │
                                    └───────────────────┘

   Platform  → bütün listeleri tutar, işlemleri yönetir
   Main      → menü; kullanıcıdan alır, Platform'a iletir, hataları yakalar
   4 Exception sınıfı → hata durumları
```

### Önerilen sunum sırası (yaklaşık 15–20 dakika)

| Sıra | Konu | Dosya | OOP konusu | Süre |
|---|---|---|---|---|
| 1 | Giriş: amaç ve problem | – | – | 2 dk |
| 2 | Kullanıcı yapısı | `User`, `Student`, `CommunityManager` | Abstract, kalıtım, super, override, protected | 4 dk |
| 3 | Topluluk ve etkinlik | `Community`, `Event`, `EventDetails`, `EventRegistration` | Constructor overloading, inner class, encapsulation | 4 dk |
| 4 | Hata yönetimi | 4 exception sınıfı | Özel exception, throw/throws | 2 dk |
| 5 | Sistemin merkezi | `Platform` | Method overloading, private yardımcı metotlar | 3 dk |
| 6 | Menü ve canlı demo | `Main` | try-catch, polymorphism | 4 dk |
| 7 | Kapanış | – | Şart kontrol tablosu | 1 dk |

**Grupta bölüşmek için öneri:**
- **1. kişi:** Giriş ve kullanıcı yapısı (Sıra 1–2)
- **2. kişi:** Topluluk, etkinlik ve inner class (Sıra 3)
- **3. kişi:** Exception'lar ve Platform (Sıra 4–5)
- **4. kişi:** Main ve canlı demo (Sıra 6–7)

Grubunuz 3 kişiyse 3. ve 4. kişinin kısımlarını birleştirebilirsiniz.

---

## 3. Bölüm bölüm kod anlatımı

### BÖLÜM 1: `User.java`, bütün kullanıcıların ortak atası

**Ne yapar?** Öğrenci ve yöneticinin ortak bilgilerini (id, ad, e-posta, şifre) ve ortak davranışlarını (şifre kontrolü, şifre değiştirme) tek bir yerde tutar.

#### 1a) Abstract sınıf ve private alanlar
```java
public abstract class User {

    private static int nextId = 1;

    private int id;
    private String name;
    private String email;
    private String password;
```
- `abstract`: `new User(...)` yazılamaz. Sistemde "sadece kullanıcı" diye biri yok; herkes ya öğrenci ya da yönetici.
- `private`: Alanlara dışarıdan doğrudan erişilemez. Bu **encapsulation**'dır.
- `static int nextId`: Bütün nesnelerin ortak kullandığı bir sayaçtır. Her yeni kullanıcıya otomatik ve benzersiz bir ID verir.

#### 1b) Constructor
```java
    public User(String name, String email, String password) {
        this.id = nextId++;
        this.name = name;
        this.email = email.toLowerCase();
        this.password = password;
    }
```
- Parametreli bir constructor. Alt sınıflar bunu `super(...)` ile çağırır.
- E-posta küçük harfe çevriliyor; böylece "Ali@..." ile "ali@..." aynı adres sayılıyor.

#### 1c) Abstract metotlar
```java
    public abstract String getRole();
    public abstract void displayInfo();
```
- Bu metotların gövdesi yok. Her alt sınıf onları **kendi bilgisine göre yazmak zorunda**, yazmazsa kod derlenmez.

#### 1d) Şifre kontrolü (encapsulation örneği)
```java
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void changePassword(String oldPassword, String newPassword) throws InvalidOperationException {
        if (!checkPassword(oldPassword)) {
            throw new InvalidOperationException("Eski şifre hatalı!");
        }
        if (newPassword.length() < 4) {
            throw new InvalidOperationException("Yeni şifre en az 4 karakter olmalıdır!");
        }
        this.password = newPassword;
    }
```
- Sınıfta `getPassword()` metodu **yok**. Şifre dışarıya hiç verilmiyor, sadece karşılaştırma yapılabiliyor.

#### 1e) Protected metot ve toString
```java
    protected void printBasicInfo() {
        System.out.println("ID       : " + id);
        System.out.println("Ad Soyad : " + name);
        System.out.println("E-posta  : " + email);
        System.out.println("Rol      : " + getRole());
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
```
- `protected`: Bu metodu sadece alt sınıflar kullanabiliyor. Ortak bilgileri yazdırmak için var. Main'in bu metoda ihtiyacı olmadığı için public yapmadık.
- `toString()`: Java'nın `Object` sınıfındaki metodu **override** ediyoruz.

> 🎤 **Hocaya söylenecek cümle:** "User sınıfını abstract yaptık çünkü sistemde tek başına bir kullanıcı yok. Ortak alanları burada topladık, alanları private yaptık, şifreyi dışarı hiç vermiyoruz, sadece checkPassword ile karşılaştırıyoruz."

---

### BÖLÜM 2: `Student.java` ve `CommunityManager.java`, kalıtım

#### 2a) Kalıtım ve öğrenciye özel alanlar
```java
public class Student extends User {

    private String studentNumber;
    private String department;
    private ArrayList<Community> joinedCommunities;
    private ArrayList<EventRegistration> registrations;
```
- `extends User`: Student, User'ın bütün özelliklerini miras alıyor. Ad, e-posta ve şifreyi tekrar yazmıyoruz.
- Öğrenciye özel olarak numara, bölüm, üye olduğu topluluklar ve etkinlik kayıtları ekleniyor.

#### 2b) Constructor overloading, this(...) ve super(...)
```java
    public Student(String name, String email, String password, String studentNumber) {
        this(name, email, password, studentNumber, "Belirtilmedi");
    }

    public Student(String name, String email, String password, String studentNumber, String department) {
        super(name, email, password);
        this.studentNumber = studentNumber;
        this.department = department;
        this.joinedCommunities = new ArrayList<>();
        this.registrations = new ArrayList<>();
    }
```
- **Constructor overloading:** Biri bölümlü, biri bölümsüz iki constructor var.
- `this(...)`: Bölümsüz olan, bölümlü olanı "Belirtilmedi" değeriyle çağırıyor. Böylece kod tekrarı olmuyor.
- `super(...)`: Üst sınıfın (User) constructor'ını çağırıyor. Constructor'ın ilk satırında olmak zorunda.

#### 2c) Abstract metotların override edilmesi
```java
    @Override
    public String getRole() {
        return "Öğrenci";
    }

    @Override
    public void displayInfo() {
        System.out.println("------ ÖĞRENCİ PROFİLİ ------");
        printBasicInfo();
        System.out.println("Öğrenci No: " + studentNumber);
        System.out.println("Bölüm     : " + department);
        System.out.println("Üye olunan topluluk sayısı: " + joinedCommunities.size());
        System.out.println("Aktif etkinlik kaydı sayısı: " + getActiveRegistrationCount());
    }
```
- `printBasicInfo()` üst sınıftaki protected metot. Ortak kısmı o yazdırıyor, öğrenciye özel satırları biz ekliyoruz.

#### 2d) Method overloading (öğrencinin kayıtlarını listeleme)
```java
    public void displayRegistrations() {
        displayRegistrations(false);
    }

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
```
- Metot adı aynı, parametre listesi farklı. Parametresiz olan bütün kayıtları gösteriyor, `true` verilirse iptal edilen etkinlikler gizleniyor.

#### 2e) Listeyi koruma (encapsulation)
```java
    public ArrayList<Community> getJoinedCommunities() {
        return new ArrayList<>(joinedCommunities);
    }
```
- Listenin kendisi yerine **kopyası** döndürülüyor. Dışarıdaki bir sınıf öğrencinin listesini izinsiz değiştiremiyor.

#### 2f) `CommunityManager`, ikinci kalıtım
```java
public class CommunityManager extends User {

    private String title;
    private Community managedCommunity;

    public CommunityManager(String name, String email, String password) {
        this(name, email, password, "Topluluk Başkanı");
    }

    public CommunityManager(String name, String email, String password, String title) {
        super(name, email, password);
        this.title = title;
        this.managedCommunity = null;
    }

    @Override
    public String getRole() {
        return "Topluluk Yöneticisi";
    }

    public boolean canManage(Event event) {
        return managedCommunity != null && event.getCommunity() == managedCommunity;
    }
```
- Projedeki ikinci kalıtım ilişkisi bu. Unvanlı ve unvansız iki constructor var (constructor overloading).
- `canManage()` **yetki kontrolü** yapıyor: Yönetici sadece kendi topluluğunun etkinliğini yönetebiliyor.

> 🎤 **Hocaya söylenecek cümle:** "Student ve CommunityManager User'dan türüyor; bunlar iki kalıtım ilişkimiz. Constructor'larda super ile ortak alanları User'a gönderiyoruz. getRole ve displayInfo iki sınıfta farklı yazıldı, bu overriding. Aynı displayInfo çağrısı öğrencide öğrenci numarasını, yöneticide ise topluluğu gösteriyor."

---

### BÖLÜM 3: `Community.java`, topluluk

**Ne yapar?** Bir topluluğun adını, açıklamasını, kategorisini, yöneticisini, üyelerini ve etkinliklerini tutar.

#### 3a) İki constructor
```java
    public Community(String name, String description, CommunityManager manager) {
        this(name, description, "Genel", manager);
    }

    public Community(String name, String description, String category, CommunityManager manager) {
        this.id = nextId++;
        this.name = name;
        this.description = description;
        this.category = category;
        this.manager = manager;
        this.members = new ArrayList<>();
        this.events = new ArrayList<>();
        if (manager != null) {
            manager.setManagedCommunity(this);
        }
    }
```
- Kategori verilmezse "Genel" atanıyor (constructor overloading).
- `manager.setManagedCommunity(this)`: Bağlantı **iki yönlü** kuruluyor; yönetici de hangi topluluğu yönettiğini biliyor.

#### 3b) Üye ekleme ve çıkarma (hata kontrolüyle)
```java
    public void addMember(Student student) throws InvalidOperationException {
        if (isMember(student)) {
            throw new InvalidOperationException("Zaten '" + name + "' topluluğunun üyesisiniz!");
        }
        members.add(student);
        student.addCommunity(this);
    }

    public void removeMember(Student student) throws InvalidOperationException {
        if (!isMember(student)) {
            throw new InvalidOperationException("'" + name + "' topluluğunun üyesi olmadığınız için ayrılamazsınız!");
        }
        members.remove(student);
        student.removeCommunity(this);
    }
```
- Aynı öğrenci iki kez üye olamıyor, üye olmayan biri de ayrılamıyor. İkisinde de exception fırlatılıyor.
- Öğrenci hem topluluğun listesine hem de kendi listesine ekleniyor. İki taraf her zaman tutarlı kalıyor.

#### 3c) Aktif etkinlikler ve toString
```java
    public ArrayList<Event> getActiveEvents() {
        ArrayList<Event> activeEvents = new ArrayList<>();
        for (Event event : events) {
            if (!event.isCancelled()) {
                activeEvents.add(event);
            }
        }
        return activeEvents;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " | Kategori: " + category + " | Üye: " + members.size()
                + " | Yönetici: " + (manager != null ? manager.getName() : "Yok");
    }
```

> 🎤 **Hocaya söylenecek cümle:** "Community sınıfı üyeleri ve etkinlikleri ArrayList'te tutuyor. Aynı topluluğa ikinci kez katılmaya çalışılırsa kendi yazdığımız InvalidOperationException fırlatılıyor."

---

### BÖLÜM 4: `Event.java` ve inner class `EventDetails`

**Ne yapar?** Etkinliği temsil eder; adı, açıklaması, tarihi, yeri ve kontenjanı vardır. Kayıt alma, iptal ve kontenjan güncelleme işlemleri burada yapılır.

#### 4a) Constructor ve kontenjan kontrolü
```java
    public Event(String title, String description, LocalDate date, String location, int capacity,
                 Community community) {
        this(title, description, date, location, capacity, community, "Ek not bulunmuyor.");
    }

    public Event(String title, String description, LocalDate date, String location, int capacity,
                 Community community, String note) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kontenjan 0'dan büyük olmalıdır!");
        }
        this.id = nextId++;
        this.title = title;
        // (diğer alan atamaları)
        this.registrations = new ArrayList<>();
        this.details = new EventDetails(note);
        community.addEvent(this);
    }
```
- Notlu ve notsuz iki constructor var.
- Kontenjan 0 veya negatifse Java'nın hazır `IllegalArgumentException`'ı fırlatılıyor. Hatalı bir etkinlik nesnesi hiç oluşmuyor.
- `new EventDetails(note)`: Inner class nesnesi burada oluşturuluyor.

#### 4b) Projenin en önemli metodu: etkinliğe kayıt
```java
    public EventRegistration registerStudent(Student student)
            throws EventFullException, AlreadyRegisteredException, InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("'" + title + "' etkinliği iptal edildiği için kayıt yapılamaz!");
        }
        if (isStudentRegistered(student)) {
            throw new AlreadyRegisteredException(student.getName(), title);
        }
        if (isFull()) {
            throw new EventFullException(title, capacity);
        }
        EventRegistration registration = new EventRegistration(student, this);
        registrations.add(registration);
        student.addRegistration(registration);
        return registration;
    }
```
Kayıttan önce **sırayla üç kontrol** yapılıyor:
1. Etkinlik iptal edildiyse → `InvalidOperationException`
2. Öğrenci zaten kayıtlıysa → `AlreadyRegisteredException`
3. Kontenjan doluysa → `EventFullException`

Üç kontrolden de geçilirse kayıt nesnesi oluşturulup hem etkinliğin hem de öğrencinin listesine ekleniyor. `throws` ifadesi, bu hataların çağıran metoda iletileceğini söylüyor; asıl yakalama Main'de yapılıyor.

#### 4c) Yardımcı metotlar
```java
    private EventRegistration findRegistration(Student student) {
        for (EventRegistration registration : registrations) {
            if (registration.getStudent() == student) {
                return registration;
            }
        }
        return null;
    }

    public boolean isStudentRegistered(Student student) {
        return findRegistration(student) != null;
    }

    public boolean isFull() {
        return registrations.size() >= capacity;
    }
```
- `findRegistration` **private**, çünkü sadece bu sınıfın içinde kullanılıyor.

#### 4d) İptal ve kontenjan güncelleme
```java
    public void cancel() throws InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("'" + title + "' etkinliği zaten iptal edilmiş!");
        }
        cancelled = true;
    }

    public void updateCapacity(int newCapacity) throws InvalidOperationException {
        if (cancelled) {
            throw new InvalidOperationException("İptal edilmiş etkinliğin kontenjanı değiştirilemez!");
        }
        if (newCapacity < registrations.size()) {
            throw new InvalidOperationException("Yeni kontenjan (" + newCapacity
                    + ") mevcut kayıt sayısından (" + registrations.size() + ") az olamaz!");
        }
        this.capacity = newCapacity;
    }
```
- Etkinlik iptal edilince silinmiyor, sadece `cancelled = true` yapılıyor. Böylece öğrenciler kayıt listelerinde "iptal edildi" yazısını görebiliyor.
- Kontenjan, kayıtlı kişi sayısının altına düşürülemiyor.

#### 4e) Inner class: `EventDetails`
```java
    public class EventDetails {

        private String note;

        public EventDetails(String note) {
            this.note = note;
        }

        public int getRemainingQuota() {
            return capacity - registrations.size();
        }

        public double getOccupancyRate() {
            return (double) registrations.size() / capacity * 100;
        }

        public String getStatusText() {
            if (cancelled) {
                return "İPTAL EDİLDİ";
            } else if (isFull()) {
                return "KONTENJAN DOLU";
            } else {
                return "Aktif (" + getRemainingQuota() + " yer kaldı)";
            }
        }

        public void printFullDetails() {
            System.out.println("========== ETKİNLİK DETAYI ==========");
            System.out.println("Etkinlik   : " + Event.this.title);
            System.out.println("Kontenjan  : " + registrations.size() + " / " + capacity);
            System.out.printf("Doluluk    : %%%.1f%n", getOccupancyRate());
            System.out.println("Durum      : " + getStatusText());
            System.out.println("Not        : " + note);
            // (diğer satırlar)
        }
    }
```
- Event'in **içinde** tanımlandı ve `static` değil. Bu yüzden Event'in private alanlarına (`capacity`, `registrations`, `cancelled`) doğrudan erişebiliyor.
- `Event.this.title` ifadesi dış sınıfın alanına açıkça erişmeyi gösteriyor.
- `(double)` dönüşümü olmasaydı tam sayı bölmesi yapılırdı ve doluluk oranı hep 0 çıkardı.
- **Nerede kullanılıyor?** `Event.toString()` içinde durum metni için, Main'deki "etkinlik detayı" ekranında ve kayıttan sonra kalan kontenjanı göstermek için.

> 🎤 **Hocaya söylenecek cümle:** "Event içine EventDetails adında bir inner class koyduk. Kalan kontenjan, doluluk oranı ve durum gibi hesaplamaları bu sınıf yapıyor. Bu bilgiler etkinlikten bağımsız bir anlam taşımadığı için ayrı dosya yerine Event'in içine yazdık. Static olmadığı için Event'in private alanlarına doğrudan erişebiliyor."

---

### BÖLÜM 5: `EventRegistration.java`, kayıt kaydı

```java
public class EventRegistration {

    private int id;
    private Student student;
    private Event event;
    private LocalDate registrationDate;

    public EventRegistration(Student student, Event event) {
        this(student, event, LocalDate.now());
    }

    public EventRegistration(Student student, Event event, LocalDate registrationDate) {
        this.id = nextId++;
        this.student = student;
        this.event = event;
        this.registrationDate = registrationDate;
    }

    public boolean isActive() {
        return !event.isCancelled();
    }
```
- Öğrenci ile etkinlik arasında **köprü** görevi görüyor: kim, hangi etkinliğe, hangi tarihte kayıt oldu.
- Tarih verilmezse bugünün tarihi kullanılıyor (constructor overloading).
- `isActive()`: Etkinlik iptal edildiyse kayıt da pasif sayılıyor.

> 🎤 **Hocaya söylenecek cümle:** "Öğrenciyle etkinliği doğrudan birbirine bağlamak yerine aralarına EventRegistration koyduk. Böylece kayıt tarihi gibi ek bilgileri de tutabiliyoruz."

---

### BÖLÜM 6: Exception sınıfları, hata yönetimi

Kendi yazdığımız 4 exception sınıfı var:

```java
public class EventFullException extends Exception {
    private int capacity;

    public EventFullException(String message) {
        super(message);
    }

    public EventFullException(String eventTitle, int capacity) {
        super("'" + eventTitle + "' etkinliğinin kontenjanı dolu! (Kontenjan: " + capacity + ")");
        this.capacity = capacity;
    }
}
```
```java
public class AlreadyRegisteredException extends Exception {
    public AlreadyRegisteredException(String studentName, String eventTitle) {
        super(studentName + " zaten '" + eventTitle + "' etkinliğine kayıtlı! Aynı etkinliğe iki kez kayıt olunamaz.");
    }
}
```
```java
public class UserNotFoundException extends Exception {
    public UserNotFoundException(String email) {
        super("'" + email + "' e-posta adresine sahip kullanıcı bulunamadı!");
    }
}
```
```java
public class InvalidOperationException extends Exception {
    public InvalidOperationException(String message) {
        super(message);
    }
}
```

| Exception | Ne zaman fırlatılır? | Fırlatıldığı yer |
|---|---|---|
| `EventFullException` | Kontenjan dolu | `Event.registerStudent` |
| `AlreadyRegisteredException` | Aynı etkinliğe ikinci kayıt | `Event.registerStudent` |
| `UserNotFoundException` | E-posta sistemde yok | `Platform.findUserByEmail` |
| `InvalidOperationException` | Diğer kural ihlalleri (yanlış şifre, tekrar üyelik, yetkisiz işlem...) | Birçok yerde |

Bunlara ek olarak Java'nın hazır exception'larını da kullanıyoruz: `NumberFormatException`, `DateTimeParseException` ve `IllegalArgumentException`.

- `extends Exception`: Hepsi **checked exception**. Derleyici bu hataları `throws` ile belirtmemizi ve try-catch ile yakalamamızı zorunlu tutuyor, böylece yakalanmadan kalamıyorlar.
- `super(message)`: Hata mesajı üst sınıfa iletiliyor ve `getMessage()` ile okunabiliyor.

> 🎤 **Hocaya söylenecek cümle:** "Hataları ayrı sınıflara böldük. Böylece Main'de kontenjan dolu hatasına ayrı, tekrar kayıt hatasına ayrı mesaj gösterebiliyoruz. Exception'dan türettiğimiz için derleyici bizi bu hataları yakalamaya zorluyor."

---

### BÖLÜM 7: `Platform.java`, sistemin merkezi

**Ne yapar?** Bütün verileri (kullanıcılar, topluluklar, etkinlikler) tutar ve ana işlemleri yürütür. Main, kullanıcıdan aldığı her isteği bu sınıfa iletir.

#### 7a) Veri listeleri (polymorphism)
```java
    private ArrayList<User> users;
    private ArrayList<Community> communities;
    private ArrayList<Event> events;
```
- `ArrayList<User>` içinde hem `Student` hem de `CommunityManager` nesneleri birlikte durabiliyor. Bu **polymorphism**'dir.

#### 7b) Öğrenci kaydı (method overloading ve doğrulama)
```java
    public Student registerStudent(String name, String email, String password, String studentNumber)
            throws InvalidOperationException {
        return registerStudent(name, email, password, studentNumber, "Belirtilmedi");
    }

    public Student registerStudent(String name, String email, String password, String studentNumber,
                                   String department) throws InvalidOperationException {
        if (!email.contains("@") || !email.contains(".")) {
            throw new InvalidOperationException("Geçersiz e-posta adresi!");
        }
        if (password.length() < 4) {
            throw new InvalidOperationException("Şifre en az 4 karakter olmalıdır!");
        }
        if (isEmailTaken(email)) {
            throw new InvalidOperationException("Bu e-posta adresi ile zaten kayıt olunmuş!");
        }
        if (isStudentNumberTaken(studentNumber)) {
            throw new InvalidOperationException("Bu öğrenci numarası ile zaten kayıt olunmuş!");
        }
        Student student = new Student(name, email, password, studentNumber, department);
        users.add(student);
        return student;
    }
```
- E-posta formatı, şifre uzunluğu, e-posta tekrarı ve öğrenci numarası tekrarı kontrol ediliyor.

#### 7c) Giriş işlemi
```java
    public User findUserByEmail(String email) throws UserNotFoundException {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        throw new UserNotFoundException(email);
    }

    public User login(String email, String password) throws UserNotFoundException, InvalidOperationException {
        User user = findUserByEmail(email);
        if (!user.checkPassword(password)) {
            throw new InvalidOperationException("Şifre hatalı!");
        }
        return user;
    }
```
- E-posta yoksa `UserNotFoundException`, şifre yanlışsa `InvalidOperationException` fırlatılıyor.
- Metot geriye `User` döndürüyor. Gerçek nesnenin öğrenci mi yönetici mi olduğuna Main bakıyor.

#### 7d) Private yardımcı metotlar
```java
    private boolean isStudentNumberTaken(String studentNumber) {
        for (User user : users) {
            if (user instanceof Student && ((Student) user).getStudentNumber().equals(studentNumber)) {
                return true;
            }
        }
        return false;
    }
```
- `instanceof` ile kullanıcının öğrenci olup olmadığına bakılıyor, sonra `(Student)` ile tür dönüşümü (cast) yapılıyor.
- Aynı şekilde `isEmailTaken` de private. İkisi de sadece bu sınıfın içinde kullanılıyor.

#### 7e) Etkinlik oluşturma (overloading ve kurallar)
```java
    public Event createEvent(CommunityManager manager, String title, String description, LocalDate date,
                             String location, int capacity) throws InvalidOperationException {
        return createEvent(manager, title, description, date, location, capacity, "Ek not bulunmuyor.");
    }

    public Event createEvent(CommunityManager manager, String title, String description, LocalDate date,
                             String location, int capacity, String note) throws InvalidOperationException {
        if (!manager.hasCommunity()) {
            throw new InvalidOperationException("Yönettiğiniz bir topluluk olmadığı için etkinlik oluşturamazsınız!");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Geçmiş bir tarihe etkinlik oluşturulamaz!");
        }
        if (capacity <= 0) {
            throw new InvalidOperationException("Kontenjan 0'dan büyük olmalıdır!");
        }
        Event event = new Event(title, description, date, location, capacity, manager.getManagedCommunity(), note);
        events.add(event);
        return event;
    }
```
- Etkinlik her zaman **yöneticinin kendi topluluğuna** ekleniyor.
- Geçmiş tarihe etkinlik açılamıyor.

#### 7f) Yetki kontrolü (tek bir private metotta)
```java
    private Event getManagedEvent(CommunityManager manager, int eventId) throws InvalidOperationException {
        Event event = findEventById(eventId);
        if (!manager.canManage(event)) {
            throw new InvalidOperationException("Bu etkinlik sizin topluluğunuza ait değil, yönetme yetkiniz yok!");
        }
        return event;
    }

    public void cancelEvent(CommunityManager manager, int eventId) throws InvalidOperationException {
        Event event = getManagedEvent(manager, eventId);
        event.cancel();
    }
```
- İptal, kontenjan güncelleme ve katılımcı listeleme işlemlerinin üçü de aynı yetki kontrolünü kullanıyor. Kontrolü tek yerde yazdığımız için kod tekrarı yok.

#### 7g) Arama (iki overloading örneği)
```java
    public ArrayList<Community> searchCommunities(String keyword) {
        // ada ve açıklamaya göre arar
    }

    public ArrayList<Community> searchCommunities(String keyword, String category) {
        ArrayList<Community> results = new ArrayList<>();
        for (Community community : searchCommunities(keyword)) {
            if (community.getCategory().equalsIgnoreCase(category)) {
                results.add(community);
            }
        }
        return results;
    }

    public ArrayList<Event> searchEvents(String keyword) {
        return searchEvents(keyword, false);
    }

    public ArrayList<Event> searchEvents(String keyword, boolean onlyActive) {
        ArrayList<Event> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        for (Event event : events) {
            if (onlyActive && event.isCancelled()) {
                continue;
            }
            if (event.getTitle().toLowerCase().contains(lowerKeyword)
                    || event.getDescription().toLowerCase().contains(lowerKeyword)
                    || event.getLocation().toLowerCase().contains(lowerKeyword)) {
                results.add(event);
            }
        }
        return results;
    }
```
- Arama büyük/küçük harfe duyarlı değil. Kısa versiyonlar uzun olanı çağırıyor, böylece kod tekrarı olmuyor.

#### 7h) Örnek veriler
```java
    public void loadSampleData() {
        try {
            CommunityManager manager1 = new CommunityManager("Mehmet Yılmaz", "mehmet@mcbu.edu.tr", "1234");
            // (diğer yöneticiler, topluluklar ve öğrenciler)
            Event hackathon = createEvent(manager1, "Mini Hackathon", "24 saatlik takım halinde yazılım yarışması.",
                    LocalDate.now().plusDays(14), "Kütüphane Konferans Salonu", 2);
            // (diğer etkinlikler)
            hackathon.registerStudent(ali);
            hackathon.registerStudent(emre);
        } catch (Exception e) {
            System.out.println("Örnek veriler yüklenirken hata oluştu: " + e.getMessage());
        }
    }
```
- Demo için 3 yönetici, 3 topluluk, 3 öğrenci ve 4 etkinlik yükleniyor.
- Hackathon'un kontenjanı **bilerek 2** yapıldı ve iki kişi kaydedildi. Böylece demoda "kontenjan dolu" hatası gösterilebiliyor.
- Tarihler `LocalDate.now().plusDays(...)` ile veriliyor; program hangi gün çalışırsa çalışsın etkinlikler ileri tarihte oluyor.

> 🎤 **Hocaya söylenecek cümle:** "Platform sistemin merkezi; verileri ArrayList'lerde tutuyor. Overloading örneklerimizin çoğu burada: registerStudent, createEvent, searchCommunities ve searchEvents. Yönetici yetki kontrolünü tek bir private metotta topladık."

---

### BÖLÜM 8: `Main.java`, menü ve hata yakalama

**Ne yapar?** Programı başlatır, menüleri gösterir, kullanıcıdan bilgi alır ve Platform'u çağırır. Fırlatılan hataları burada yakalayıp kullanıcıya gösterir.

#### 8a) Güvenli sayı okuma (try-catch)
```java
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Hata: Lütfen geçerli bir sayı giriniz!");
            }
        }
    }
```
- Kullanıcı menüye harf yazarsa program çökmüyor, uyarı verip tekrar soruyor.

#### 8b) Tarih okuma
```java
    private static LocalDate readDate(String message) {
        while (true) {
            String input = readText(message);
            try {
                return LocalDate.parse(input, Event.DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Hata: Tarih gg.aa.yyyy formatında olmalıdır! (Örnek: 25.12.2026)");
            }
        }
    }
```

#### 8c) Giriş ve polymorphism
```java
        try {
            User user = platform.login(email, password);
            System.out.println("Giriş başarılı! Hoş geldin " + user.getName() + " (" + user.getRole() + ")");

            if (user instanceof Student) {
                studentMenu((Student) user);
            } else if (user instanceof CommunityManager) {
                managerMenu((CommunityManager) user);
            }
        } catch (UserNotFoundException e) {
            System.out.println("Giriş başarısız: " + e.getMessage());
        } catch (InvalidOperationException e) {
            System.out.println("Giriş başarısız: " + e.getMessage());
        }
```
- `login` geriye `User` döndürüyor. `user.getRole()` çağrıldığında gerçek nesnenin metodu çalışıyor (polymorphism).
- `instanceof` ile kullanıcının türüne göre doğru menü açılıyor.

#### 8d) Etkinliğe kayıt: üç ayrı catch bloğu
```java
    private static void registerToEventMenu(Student student) {
        platform.listActiveEvents();
        int eventId = readInt("Kayıt olmak istediğiniz etkinlik ID: ");
        try {
            EventRegistration registration = platform.registerToEvent(student, eventId);
            System.out.println("Kayıt başarılı! Kayıt numaranız: " + registration.getId());
            System.out.println("Kalan kontenjan: " + registration.getEvent().getDetails().getRemainingQuota());
        } catch (EventFullException e) {
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        } catch (AlreadyRegisteredException e) {
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        } catch (InvalidOperationException e) {
            System.out.println("Kayıt yapılamadı: " + e.getMessage());
        }
    }
```
- `Event`'te fırlatılan hatalar Platform'dan geçip burada yakalanıyor.
- Kayıt başarılıysa kalan kontenjan **inner class** üzerinden gösteriliyor.

#### 8e) Öğrenci menüsü (her işlem try içinde)
```java
            try {
                switch (choice) {
                    case 1:
                        student.displayInfo();
                        break;
                    case 4:
                        platform.listCommunities();
                        platform.joinCommunity(student, readInt("Katılmak istediğiniz topluluk ID: "));
                        System.out.println("Topluluğa başarıyla katıldınız.");
                        break;
                    case 8:
                        Event event = platform.findEventById(readInt("Etkinlik ID: "));
                        event.getDetails().printFullDetails();
                        break;
                    case 10:
                        int listChoice = readInt("1) Tüm kayıtlar  2) Sadece aktif kayıtlar : ");
                        if (listChoice == 2) {
                            student.displayRegistrations(true);
                        } else {
                            student.displayRegistrations();
                        }
                        break;
                    // (diğer menü seçenekleri)
                }
            } catch (InvalidOperationException e) {
                System.out.println("Hata: " + e.getMessage());
            }
```
- Bir işlemde hata çıksa bile program kapanmıyor, kullanıcı menüye geri dönüyor.
- `case 10`'da overload edilmiş iki metottan biri, kullanıcının seçimine göre çağrılıyor.

#### 8f) Overloading'in kullanıcı girdisine göre seçilmesi
```java
            if (department.isEmpty()) {
                student = platform.registerStudent(name, email, password, studentNumber);
            } else {
                student = platform.registerStudent(name, email, password, studentNumber, department);
            }
```
- Bölüm boş bırakılırsa kısa metot, doldurulursa uzun metot çağrılıyor. Overloading'in gerçek kullanımı bu.

> 🎤 **Hocaya söylenecek cümle:** "Main sadece kullanıcıyla konuşuyor, asıl işi Platform yapıyor. Bütün hatalar burada try-catch ile yakalanıyor. Kullanıcı yanlış bir şey yazsa bile program çökmüyor, menüye geri dönüyor."

---

## 4. Bir işlemin baştan sona akışı

Hoca "sınıflar birbiriyle nasıl çalışıyor?" diye sorarsa bu örneği anlatın. Senaryo: **Ayşe, Java Atölyesi'ne kayıt oluyor.**

```
1. Main.studentMenu         → Ayşe menüde 9'u seçer
2. Main.registerToEventMenu → readInt ile etkinlik ID'si (1) alınır
3. Platform.registerToEvent → findEventById(1) ile etkinlik bulunur
4. Event.registerStudent    → Kontrol 1: iptal edilmiş mi?   Hayır
                            → Kontrol 2: zaten kayıtlı mı?   Hayır
                            → Kontrol 3: kontenjan dolu mu?  Hayır
                            → new EventRegistration(ayse, event)
                            → etkinliğin listesine ve Ayşe'nin listesine eklenir
5. Main                     → "Kayıt başarılı!" yazar
                            → EventDetails.getRemainingQuota() ile kalan yeri gösterir
```

Ayşe **dolu olan Hackathon'u** seçerse ne olur?
```
4. Event.registerStudent → Kontrol 3: doluluk → throw new EventFullException(...)
3. Platform              → hatayı yakalamaz, throws ile yukarı iletir
2. Main                  → catch (EventFullException e) bloğu yakalar
                         → "Kayıt yapılamadı: 'Mini Hackathon' etkinliğinin kontenjanı dolu!"
```

> 🎤 **Hocaya söylenecek cümle:** "Hata en alttaki Event sınıfında oluşuyor, Platform onu yukarı iletiyor, Main'de yakalanıp kullanıcıya gösteriliyor. Böylece her sınıf kendi işini yapıyor: Event kuralları kontrol ediyor, Main de kullanıcıyla konuşuyor."

---

## 5. Canlı demo senaryosu

**Hazır hesaplar (bütün şifreler: `1234`):**

| Rol | E-posta | Not |
|---|---|---|
| Yönetici | mehmet@mcbu.edu.tr | Yazılım Topluluğu (ID 1) |
| Yönetici | zeynep@mcbu.edu.tr | Müzik Topluluğu (ID 2) |
| Yönetici | can@mcbu.edu.tr | Doğa Sporları Topluluğu (ID 3) |
| Öğrenci | ali@ogr.mcbu.edu.tr | Yazılım Topluluğu üyesi, Hackathon'a kayıtlı |
| Öğrenci | ayse@ogr.mcbu.edu.tr | Müzik Topluluğu üyesi, hiçbir etkinliğe kayıtlı değil |
| Öğrenci | emre@ogr.mcbu.edu.tr | Bölümü girilmemiş, Hackathon'a kayıtlı |

Etkinlik ID'leri: **1** Java Atölyesi (30 kişi), **2** Mini Hackathon (2 kişi, **dolu**), **3** Akustik Müzik Gecesi, **4** Spil Dağı Yürüyüşü.

**Adımlar:**

1. **Programı başlatın.** Kullanıcı, topluluk ve etkinlik sayısının ekrana geldiğini gösterin (6 kullanıcı, 3 topluluk, 4 etkinlik).
2. **Ana menü → 3:** Toplulukları listeleyin.
3. **Ana menü → 2:** `ayse@ogr.mcbu.edu.tr` / `1234` ile giriş yapın.
4. **1:** Profili görüntüleyin. Burada `Student.displayInfo` metodunun override edilmiş hali çalışıyor.
5. **4 → 1:** Yazılım Topluluğu'na katılın. Sonra **4 → 1** ile tekrar katılmayı deneyin ve "Zaten üyesisiniz" hatasını gösterin.
6. **8 → 1:** Etkinlik detayını açın. Bu ekranı inner class çiziyor, doluluk oranı ve kalan kontenjan görünüyor.
7. **9 → 2:** Mini Hackathon'a kayıt olmayı deneyin. **Kontenjan dolu** hatası gelecek (EventFullException).
8. **9 → 1:** Java Atölyesi'ne kayıt olun. Kayıt başarılı mesajı ve kalan kontenjan görünecek.
9. **9 → 1:** Aynı etkinliğe tekrar kayıt olmayı deneyin. **Zaten kayıtlı** hatası gelecek (AlreadyRegisteredException).
10. **10 → 1:** Kayıtlı olduğunuz etkinlikleri listeleyin. **0** ile çıkış yapın.
11. **2:** `mehmet@mcbu.edu.tr` / `1234` ile yönetici olarak giriş yapın. **1** ile yönetici profilini açın; aynı `displayInfo` metodu bu sefer farklı çıktı veriyor (overriding).
12. **4:** Yeni etkinlik oluşturun. Tarih sorusuna önce `32.13.2026` yazıp format hatasını gösterin, sonra geçerli ve ileri bir tarih girin.
13. **6 → 1:** Java Atölyesi'nin katılımcılarını gösterin. Ayşe listede olacak.
14. **7 → 2 → 1:** Hackathon kontenjanını 1'e düşürmeyi deneyin. "Mevcut kayıt sayısından az olamaz" hatası gelecek.
15. **8 → 3 → E:** Müzik Topluluğu'nun etkinliğini iptal etmeyi deneyin. "Yönetme yetkiniz yok" hatası gelecek.
16. **8 → 1 → E:** Java Atölyesi'ni iptal edin. **0** ile çıkış yapın.
17. Tekrar Ayşe ile giriş yapın. **10 → 1** ile kayıtları açın; "ETKİNLİK İPTAL EDİLDİ" yazısı görünecek. Sonra **10 → 2** ile sadece aktif kayıtları gösterin (overloading).
18. **12:** Arama menüsünü açın. Önce **2** ile `topluluk` kelimesi ve `Spor` kategorisiyle arayın. Sonra **4** ile `java` aratın; atölye iptal edildiği için sonuç 0 çıkacak (overloading).
19. Çıkış yapın. **2** ile `yok@mail.com` ile giriş yapmayı deneyin; UserNotFoundException mesajı gelecek. Menüye `abc` yazın; NumberFormatException yakalanacak. **0** ile programı kapatın.

---

## 6. Hocanın sorabileceği sorular

1. **User sınıfını neden abstract yaptınız?**
   Sistemde sadece "kullanıcı" olan biri yok, herkes öğrenci ya da yönetici. Abstract yapınca `new User()` yazılamıyor ve alt sınıflar abstract metotları yazmak zorunda kalıyor.

2. **Abstract class ile interface arasındaki fark nedir?**
   Abstract class alan (değişken), constructor ve gövdesi olan metot içerebilir, ama bir sınıf sadece bir sınıftan türeyebilir. Interface ise bir sözleşmedir ve bir sınıf birden fazla interface uygulayabilir. Bizim ortak alanlarımız (ad, e-posta, şifre) ve ortak bir constructor'ımız olduğu için abstract class daha uygundu.

3. **super ne işe yarıyor, nerede kullandınız?**
   Üst sınıfın constructor'ını ya da metodunu çağırır. `Student` ve `CommunityManager` constructor'larında `super(name, email, password)` var. Exception sınıflarında da `super(message)` kullandık.

4. **super() neden constructor'ın ilk satırında olmak zorunda?**
   Çünkü alt sınıf nesnesi kurulmadan önce üst sınıf kısmının hazır olması gerekiyor. Java bunu derleme sırasında kontrol ediyor.

5. **this(...) ne işe yarıyor?**
   Aynı sınıftaki başka bir constructor'ı çağırıyor. Örneğin `Student`'ın 4 parametreli constructor'ı, 5 parametreli olanı "Belirtilmedi" bölümüyle çağırıyor. Böylece kod tekrarı olmuyor.

6. **Overloading ile overriding arasındaki fark nedir?**
   Overloading aynı sınıfta aynı isimli ama farklı parametreli metotlardır ve derleme zamanında hangisinin çağrılacağı belli olur (`searchEvents`). Overriding ise alt sınıfın üst sınıftaki metodu yeniden yazmasıdır ve çalışma zamanında belli olur (`displayInfo`).

7. **Sadece dönüş tipi farklı olan iki metot overload sayılır mı?**
   Hayır. Parametre listesi farklı olmalı. Sadece dönüş tipi farklıysa kod derlenmez.

8. **@Override yazmasaydınız ne olurdu?**
   Kod yine çalışırdı. Ama metot adını yanlış yazsaydık derleyici hata vermezdi, yeni bir metot oluşmuş olurdu. `@Override` bu hatayı derleme sırasında yakalatıyor.

9. **Polymorphism projenizde nerede var?**
   `ArrayList<User> users` listesinde hem öğrenciler hem yöneticiler duruyor. `login()` geriye `User` döndürüyor, ama `getRole()` çağrıldığında gerçek nesnenin metodu çalışıyor.

10. **instanceof'u neden kullandınız?**
    Giriş yapan kullanıcının gerçek türüne göre öğrenci ya da yönetici menüsünü açmak için. Ayrıca öğrenci numarası kontrolünde, listedeki kullanıcının öğrenci olup olmadığını anlamak için.

11. **Encapsulation'ı nasıl uyguladınız?**
    Bütün alanlar private. Şifreyi döndüren bir getter yok, sadece `checkPassword` var. Listelerin getter'ları kopya döndürüyor, böylece dışarıdan kimse listeyi doğrudan değiştiremiyor.

12. **protected'ı nerede kullandınız, neden?**
    `User.printBasicInfo()` protected. Bu metodu sadece alt sınıflar kendi `displayInfo` metotlarında kullanıyor. `Main`'in buna erişmesine gerek yok.

13. **private metot örneği var mı?**
    Var: `Event.findRegistration`, `Platform.isEmailTaken`, `isStudentNumberTaken`, `getManagedEvent`. Bunlar sadece sınıfın içinde kullanılan yardımcı metotlar.

14. **Inner class ile static nested class arasındaki fark nedir?**
    Inner class bir dış sınıf nesnesine bağlıdır ve onun alanlarına erişebilir. Static nested class ise dış sınıf nesnesi olmadan oluşturulabilir ama instance alanlarına doğrudan erişemez. `EventDetails` kalan kontenjan için `capacity` ve `registrations` alanlarını okuması gerektiği için inner class yaptık.

15. **Event.this.title ne demek?**
    Inner class içinden dış sınıfın (`Event`) `title` alanına açıkça erişmek demek. Bizim kodda isim çakışması olmadığı için sadece `title` yazmak da yeterdi. Konuyu göstermek için açık halini yazdık.

16. **Kendi exception'larınızı neden Exception'dan türettiniz, RuntimeException'dan değil?**
    Exception'dan türeyince checked exception oluyor. Derleyici bizi bu hataları `throws` ile belirtmeye ve try-catch ile yakalamaya zorluyor. Böylece kontenjan dolması gibi bir durumun yakalanmaması mümkün olmuyor.

17. **throw ile throws farkı nedir?**
    `throw` bir hatayı o anda fırlatır (`throw new EventFullException(...)`). `throws` ise metot imzasında bu metodun hangi hataları fırlatabileceğini belirtir.

18. **Neden birden fazla catch bloğu kullandınız?**
    Her hata türüne ayrı tepki verebilmek için. `Main.registerToEventMenu` içinde kontenjan dolu, zaten kayıtlı ve geçersiz işlem hataları ayrı ayrı yakalanıyor.

19. **Kullanıcı menüye harf girerse ne olur?**
    `Integer.parseInt` bir `NumberFormatException` fırlatır. `readInt` metodu bunu yakalıyor, hata mesajı gösteriyor ve tekrar soruyor. Program çökmüyor.

20. **Kontenjan kontrolü nasıl çalışıyor?**
    `Event.isFull()` metodu `registrations.size() >= capacity` koşuluna bakıyor. Doluysa `registerStudent` metodu `EventFullException` fırlatıyor.

21. **Aynı öğrenci iki kez kayıt olamıyor, bu nasıl kontrol ediliyor?**
    `isStudentRegistered` metodu kayıt listesinde o öğrenciyi arıyor. Bulursa `AlreadyRegisteredException` fırlatılıyor.

22. **Bir yönetici başka topluluğun etkinliğini iptal edebilir mi?**
    Hayır. `Platform.getManagedEvent` metodu `manager.canManage(event)` ile etkinliğin yöneticinin kendi topluluğuna ait olup olmadığına bakıyor. Değilse `InvalidOperationException` fırlatıyor.

23. **Etkinlik iptal edilince kayıtlar ne oluyor?**
    Kayıtlar silinmiyor. `EventRegistration.isActive()` false dönüyor ve öğrenci kendi listesinde "ETKİNLİK İPTAL EDİLDİ" yazısını görüyor. İptal edilmiş etkinliğe yeni kayıt da yapılamıyor.

24. **Neden ArrayList kullandınız, dizi kullanmadınız?**
    ArrayList'in boyutu dinamik. Kaç öğrenci ya da etkinlik olacağını önceden bilmiyoruz. Ayrıca `add`, `remove`, `contains` gibi hazır metotları var.

25. **static nextId ne işe yarıyor?**
    Bütün nesneler ortak bir sayaç kullanıyor. Her yeni nesne oluşunca sayaç bir artıyor, böylece her nesneye benzersiz bir ID veriliyor.

26. **Geçmiş tarihli etkinlik oluşturulabilir mi?**
    Hayır. `createEvent` içinde `date.isBefore(LocalDate.now())` kontrolü var. Tarih formatı yanlış girilirse de `DateTimeParseException` yakalanıp tarih tekrar soruluyor.

27. **Program kapanınca veriler kayboluyor mu?**
    Evet, çünkü veriler bellekte, ArrayList içinde duruyor. İleride dosyaya yazma (File I/O) ya da veritabanı eklenerek kalıcı hale getirilebilir.

28. **Main sınıfında constructor'ı neden private yaptınız?**
    Main sınıfının bütün metotları static, ondan nesne oluşturmaya gerek yok. Private constructor ile nesne oluşturulmasını engelledik.

29. **Community ile Student arasındaki ilişki nasıl kuruluyor?**
    İki yönlü kuruluyor. `Community.addMember` öğrenciyi topluluğun üye listesine ekliyor, aynı anda `student.addCommunity(this)` ile öğrencinin listesine de topluluğu ekliyor. Böylece iki taraf her zaman tutarlı kalıyor.

30. **Kontenjanı mevcut kayıt sayısından aza düşürmek mümkün mü?**
    Hayır. `Event.updateCapacity` bu durumda `InvalidOperationException` fırlatıyor.

---

## 7. OOP şartları kontrol tablosu

| Şart | Durum | Nerede |
|---|---|---|
| En az 2 inheritance | ✅ 2 (+4) | `Student extends User`, `CommunityManager extends User`. Ek olarak 4 exception sınıfı `extends Exception` |
| super kullanımı | ✅ | `Student.java` ve `CommunityManager.java` constructor'ları, bütün exception sınıfları |
| En az 1 abstract class / interface | ✅ | `User.java` (abstract class, 2 abstract metot) |
| Abstract metotların override edilmesi | ✅ | `getRole()` ve `displayInfo()` → `Student.java`, `CommunityManager.java` |
| En az 3 method overloading | ✅ 5 | `registerStudent`, `createEvent`, `searchCommunities`, `searchEvents` (hepsi `Platform.java`); `displayRegistrations` (`Student.java`) |
| En az 20 metot | ✅ 100'den fazla | `login`, `findUserByEmail`, `joinCommunity`, `leaveCommunity`, `createEvent`, `registerToEvent`, `cancelRegistration`, `cancelEvent`, `updateEventCapacity`, `showEventParticipants`, `searchEvents`, `addMember`, `removeMember`, `registerStudent`, `unregisterStudent`, `isFull`, `cancel`, `updateCapacity`, `displayParticipants`, `getRemainingQuota`, `getOccupancyRate`, `printFullDetails`, `changePassword`, `checkPassword`... |
| Her sınıfta constructor | ✅ | 12 sınıfın ve `EventDetails` inner class'ının hepsinde var (`Main`'de private constructor) |
| Parametreli constructor | ✅ | `Main` dışındaki bütün sınıflarda |
| Constructor overloading | ✅ 7 sınıfta | `Student`, `CommunityManager`, `Community`, `Event`, `EventRegistration`, `EventFullException`, `AlreadyRegisteredException` |
| En az 2 exception | ✅ 4 özel + 3 hazır | Özel: `EventFullException`, `AlreadyRegisteredException`, `UserNotFoundException`, `InvalidOperationException`. Hazır: `NumberFormatException`, `DateTimeParseException`, `IllegalArgumentException` |
| try-catch kullanımı | ✅ | `Main.java`: `readInt`, `readDate`, `registerMenu`, `loginMenu`, `studentMenu`, `registerToEventMenu` (3 catch), `managerMenu`, `changePasswordMenu`; ayrıca `Platform.loadSampleData` |
| private / public / protected | ✅ | private: bütün alanlar ve yardımcı metotlar; protected: `User.printBasicInfo()`; public: dışarıya açık metotlar |
| Encapsulation | ✅ | Private alanlar, getter/setter'lar, şifre getter'ı yok, listeler kopya olarak dönüyor |
| En az 1 nested class | ✅ | `Event.EventDetails` (inner class) → `Event.java`. Kullanıldığı yerler: `Event` constructor'ı, `toString`, `Main` (detay ekranı, kalan kontenjan) |
| ArrayList ile veri tutma | ✅ | `Platform`, `Community`, `Student`, `Event` |
| Harici kütüphane yok | ✅ | Sadece `java.util` ve `java.time` |

---

## 8. Kapanış ve ipuçları

> "Özetle projemizde iki kalıtım ilişkisi, bir abstract sınıf, beş method overloading örneği, her sınıfta constructor, dört özel exception, private, protected ve public erişim belirleyicileri ve bir inner class kullandık. Hepsi gerçek bir işlev için kullanılıyor. İleride verileri dosyaya ya da veritabanına kaydederek sistemi kalıcı hale getirebiliriz. Dinlediğiniz için teşekkürler, sorularınızı alabiliriz."

**Sunum ipuçları:**
- Demoya başlamadan önce programı bir kez çalıştırıp deneyin. Windows'ta Türkçe karakterler bozuk çıkarsa terminalde önce `chcp 65001` yazın.
- Kod gösterirken dosyanın tamamını kaydırmayın. Bu rehberdeki parçalara odaklanın. VS Code'da `Ctrl + P` ile dosyayı, `Ctrl + Shift + O` ile dosyadaki metodu bulup doğrudan oraya gidebilirsiniz.
- Hoca bir kavramı sorduğunda "şu dosyada, şu metotta" diye yerini gösterin.

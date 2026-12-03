# Iris PCA ve AOP İzleme Projesi

**Ders:** Nesneye Yönelik Programlama (Java)  
**Proje:** Iris veri setinde Temel Bileşenler Analizi (PCA) ve Aspect Oriented Programming (AOP) ile izleme

## Grup üyeleri

- Sümeyye Hatice Ermiş — 1250505034
- Nisanur Dermenci — 1240505802

## Projenin amacı

Bu proje, Iris veri setindeki dört sayısal özelliği kullanarak PCA uygular ve veriyi iki temel bileşene indirger. Spring AOP ile seçilen metotların çalışma süreleri, çağrı sayıları ve hata durumları izlenir. İşlem sonuçları CSV ve SVG dosyalarına kaydedilir.

## Kullanılan teknolojiler

- Java 17
- Maven
- Spring Context ve Spring AOP
- AspectJ
- Apache Commons Math

## Iris veri seti

Veri setinde 150 çiçeğe ait kayıt vardır. Her kayıtta çanak yaprak uzunluğu, çanak yaprak genişliği, taç yaprak uzunluğu, taç yaprak genişliği ve çiçek türü bulunur. Üç tür vardır: setosa, versicolor ve virginica. PCA hesabında dört sayısal özellik kullanılır; tür bilgisi grafikte noktaları renklendirmek için kullanılır.

## Proje yapısı

```text
src/main/java/com/group/irispca
├── Main.java
├── annotation/Monitored.java
├── aop/MonitoringAspect.java
├── config/AppConfig.java
├── model/IrisRecord.java
├── model/PcaResult.java
└── service
    ├── DatasetService.java
    ├── PcaAnalyzer.java
    ├── PcaService.java
    └── VisualizationService.java

src/main/resources/data/iris.csv
```

## Çalıştırma

Bilgisayarınızda JDK 17 veya üzeri ve Maven kurulu olmalıdır.

1. Proje klasörünü VS Code veya IntelliJ IDEA ile açın.
2. Terminalde proje ana klasöründe olduğunuzu kontrol edin; bu klasörde `pom.xml` bulunmalıdır.
3. Bağımlılıkları indirip projeyi derlemek için:

```bash
mvn clean compile
```

4. Programı çalıştırmak için:

```bash
mvn exec:java
```

## Üretilen dosyalar

Program çalıştığında proje ana klasöründe aşağıdaki çıktılar oluşur:

- `output/pca_results.csv`: Her çiçeğin PC1 ve PC2 koordinatları.
- `output/pca_visualization.svg`: Türleri renklere göre gösteren PCA dağılım grafiği.
- `output/performance_metrics.csv`: İzlenen metotların çağrı sayısı, hata sayısı, toplam, ortalama ve maksimum süreleri.
- `logs/application.log`: Metot başlangıç, bitiş, süre ve hata kayıtları.

## PCA yöntemi

1. Dört özellik için ortalama hesaplanır.
2. Örnek standart sapma hesaplanır.
3. Veriler standartlaştırılır.
4. Kovaryans matrisi oluşturulur.
5. Özdeğer ve özvektörler hesaplanır.
6. Özdeğerler büyükten küçüğe sıralanır.
7. En büyük iki özdeğere karşılık gelen özvektörler seçilir.
8. Veri bu iki bileşene yansıtılır.

## AOP yaklaşımı

`@Monitored` açıklaması, izlenmesi istenen metotların üzerine eklenir. `MonitoringAspect` sınıfındaki `@Around` tavsiyesi bu metot çağrılarını çevreler. Metot başlamadan zaman alınır; başarılı veya hatalı bitişi loglanır; `finally` bloğunda geçen süre hesaplanıp performans tablosuna eklenir. Böylece izleme kodu PCA ve veri okuma iş mantığından ayrı tutulur.

## Nesneye yönelik programlama bağlantısı

- `IrisRecord` ve `PcaResult` sınıfları nesnelerin verilerini kapsüller.
- Constructor metotları nesneleri başlangıç değerleriyle oluşturur.
- `private` alanlar ve getter/setter metotları kapsüllemeyi gösterir.
- `PcaAnalyzer` arayüzü PCA işleminin sözleşmesini tanımlar; `PcaService` bu arayüzü uygular.
- `IrisRecord` sınıfı `toString()` metodunu override eder.
- `DatasetService`, `PcaService` ve `VisualizationService` farklı sorumlulukları ayrı sınıflarda tutar.

## Hata kontrolleri

CSV dosyasının bulunamaması, sütun sayısının yanlış olması, sayısal olmayan ölçüm, geçersiz çiçek türü, boş veri ve PCA için yetersiz kayıt gibi durumlar kontrol edilir. AOP katmanı izlenen metotlardan gelen hataları loglar ve hatanın üst katmana iletilmesini sağlar.

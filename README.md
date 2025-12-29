# Mobile App - Kotlin Android

Modern bir Kotlin Android uygulaması. Clean Architecture, Jetpack Compose ve Firebase kullanılarak geliştirilmiştir.

## Özellikler

- ✅ Modern UI/UX tasarımı (Material 3)
- ✅ Jetpack Compose ile tamamen bildirimsel UI
- ✅ Clean Architecture yapısı
- ✅ Firebase Authentication
- ✅ Firebase Firestore
- ✅ Firebase Cloud Messaging
- ✅ Hilt Dependency Injection
- ✅ MVVM Pattern
- ✅ Coroutines & Flow
- ✅ Navigation Component

## Teknolojiler

- **Kotlin** - Modern programlama dili
- **Jetpack Compose** - Bildirimsel UI framework
- **Material 3** - Modern tasarım sistemi
- **Firebase** - Backend servisleri
- **Hilt** - Dependency injection
- **Coroutines** - Asenkron programlama
- **Flow** - Reaktif data stream
- **Navigation** - Sayfa yönetimi

## Proje Yapısı

```
app/
├── data/           # Data katmanı (Repository implementasyonları)
├── domain/         # Domain katmanı (Entities, Repository interfaceleri)
├── di/             # Dependency Injection modülleri
├── features/       # Feature-based modüller
│   ├── auth/       # Kimlik doğrulama
│   ├── home/       # Ana sayfa
│   └── reports/    # Rapor yönetimi
├── navigation/     # Navigation yapısı
├── services/       # Servisler (Messaging vb.)
└── ui/theme/       # Tema ve stil tanımlamaları
```

## Kurulum

1. Projeyi klonlayın
2. Android Studio'da açın
3. Firebase projenizi oluşturun ve `google-services.json` dosyasını `app/` klasörüne ekleyin
4. Gradle sync yapın
5. Uygulamayı çalıştırın

## Firebase Kurulumu

1. [Firebase Console](https://console.firebase.google.com/) üzerinden yeni proje oluşturun
2. Android uygulaması ekleyin (Package name: `com.example.mobileapp`)
3. `google-services.json` dosyasını indirin ve `app/` klasörüne ekleyin
4. Firebase Authentication'ı etkinleştirin (Email/Password)
5. Firestore Database oluşturun
6. (Opsiyonel) Cloud Messaging'i yapılandırın

## Gereksinimler

- Android Studio Hedgehog | 2023.1.1 veya üzeri
- JDK 17
- Android SDK 34
- Min SDK 24 (Android 7.0)

## Lisans

Bu proje eğitim amaçlıdır.

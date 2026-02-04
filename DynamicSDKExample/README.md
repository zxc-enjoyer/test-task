# Crypto Wallet Android App

Простое Android приложение с Web3 аутентификацией и функциональностью крипто кошелька с использованием Dynamic SDK.

## 📋 Обзор

Приложение демонстрирует базовые операции с блокчейном: вход, просмотр баланса и отправка транзакций в Ethereum Sepolia testnet.

## 🎯 Экраны

### 1. Login Screen
- Email OTP аутентификация через Dynamic SDK
- Поле ввода email
- Кнопка "Send OTP"
- Диалог верификации OTP

### 2. Wallet Details Screen
- Отображение адреса кошелька (EVM)
- Показ текущей сети (Sepolia - Chain ID: 11155111)
- Отображение баланса в ETH
- Кнопка "Send Transaction" → переход к отправке
- Кнопка "Copy Address"
- Кнопка "Logout"

### 3. Send Transaction Screen
- Поле ввода адреса получателя
- Поле ввода суммы (ETH)
- Кнопка "Send Transaction"
- Показ статуса транзакции (loading/success/error)
- Отображение хеша транзакции при успехе

## 🏗️ Архитектура

- **MVVM**: Model-View-ViewModel
- **Jetpack Compose**: Современный UI
- **Kotlin Coroutines + StateFlow**: Асинхронная работа
- **Material Design 3**: Современный дизайн
- **Dynamic SDK**: Web3 аутентификация и операции

## 🚀 Запуск

1. Откройте проект в Android Studio
2. Убедитесь что используете `ExampleApp/DynamicSDKExample` папку
3. Запустите приложение на эмуляторе или устройстве

## 🔧 Настройка

### Dynamic SDK
Приложение использует тестовый environment ID. Для продакшена:
1. Зарегистрируйтесь на https://app.dynamic.xyz
2. Создайте новый проект
3. Замените `environmentId` в `MainActivity.kt`

### Sepolia Testnet
Для получения тестовых ETH:
- **Google Cloud Faucet**: https://cloud.google.com/application/web3/faucet/ethereum/sepolia
- **Alchemy Faucet**: https://www.alchemy.com/faucets/ethereum-sepolia

## 📦 Структура проекта

```
Screens/CryptoWallet/
├── Route.kt                    # Навигационные маршруты
├── LoginScreen.kt             # Экран входа
├── LoginViewModel.kt          # ViewModel для входа
├── WalletDetailsScreen.kt     # Экран деталей кошелька
├── WalletDetailsViewModel.kt  # ViewModel для деталей
├── SendTransactionScreen.kt   # Экран отправки транзакций
├── SendTransactionViewModel.kt # ViewModel для транзакций
└── CryptoWalletApp.kt        # Навигация приложения
```

## ✅ Требования выполнены

### Must Have:
- ✅ Jetpack Compose UI
- ✅ MVVM архитектура
- ✅ Kotlin Coroutines + StateFlow
- ✅ Dynamic SDK интеграция
- ✅ Email OTP аутентификация
- ✅ Отображение баланса в Sepolia testnet
- ✅ Функциональность отправки транзакций
- ✅ Обработка ошибок
- ✅ Состояния загрузки

### Nice to Have:
- ✅ Material Design 3
- ✅ Pull-to-refresh на Wallet Details
- ✅ Валидация ввода

## 🔍 Ключевые функции

### Аутентификация
```kotlin
// Отправка OTP
sdk.auth.email.sendOTP(email)

// Верификация OTP
sdk.auth.email.verifyOTP(code)

// Проверка состояния
sdk.auth.isAuthenticatedFlow.collect { }
```

### Баланс кошелька
```kotlin
val wallet = sdk.wallets.userWallets.firstOrNull { it.chain.uppercase() == "EVM" }
val balance = sdk.wallets.getBalance(wallet)
```

### Отправка транзакции
```kotlin
val txHash = sdk.evm.sendTransaction(
    to = recipientAddress,
    value = amountInWei.toString(),
    wallet = wallet
)
```

## 🐛 Устранение проблем

### OAuth Redirect не работает
Убедитесь что `redirectUrl` в `ClientProps` совпадает со схемой в `AndroidManifest.xml`.

### Кошелек не найден
Убедитесь что пользователь аутентифицирован и имеет EVM кошелек.

### Транзакция не отправляется
Проверьте что у кошелька достаточно ETH на балансе для gas fees.

## 📱 Скриншоты

*Приложение включает 3 основных экрана с современным Material Design 3 интерфейсом*

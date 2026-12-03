# AirSense — Aplicativo Android

Projeto mobile inicial do TCC AirSense, desenvolvido em Kotlin + Jetpack Compose.

## Abrir no Android Studio
1. Extraia o ZIP.
2. Abra a pasta `AirSense_Android` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Se solicitado, instale o Android SDK 35 e use JDK 17.
5. Execute em um emulador ou celular Android com depuração USB.

## Telas incluídas
- Login de usuário
- Login administrativo
- Painel inicial
- Monitoramento do ar (AQI, CO₂, PM2.5 e VOC)
- Monitoramento do clima (temperatura, umidade, pressão e luminosidade)
- Plantas
- Alertas
- Histórico
- Perfil e saída

## Importante sobre os dados
Os indicadores atualmente exibidos são dados demonstrativos para apresentação e teste da interface. Eles ainda não representam leituras reais de sensores. A autenticação também está em modo demonstrativo nesta primeira entrega: os botões de entrada abrem os painéis para permitir testar as telas.

A segunda entrega será a API Spring Boot para IntelliJ, com autenticação real, perfis de usuário/administrador, banco de dados e endpoints para integrar este aplicativo.

## Endereço da API
A integração Retrofit será adicionada/conectada na etapa da API. Para emulador Android, o endereço local do computador normalmente usa `http://10.0.2.2:8080/`; em celular físico, use o IP local do computador na rede Wi-Fi.

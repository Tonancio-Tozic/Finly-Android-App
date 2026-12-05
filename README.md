# 💳 Finly — Financial Management & AI Assistant Android App

**Finly** es una aplicación móvil nativa para Android diseñada para la gestión financiera personal avanzada, el rastreo de ingresos y gastos, análisis de tarjetas de crédito y débito, detección de "gastos hormiga", y asesoramiento financiero inteligente en tiempo real mediante un chatbot interactivo impulsado por IA.

---

## 📱 Capturas de Pantalla (Screenshots)

### 1. Acceso y Dashboard Principal

#### 🔑 Inicio de Sesión
![Inicio de Sesión](screenshots/01_login.png)
*Pantalla de bienvenida con tipografía a medida, validaciones de contraseña y selección de perfil.*

#### 📊 Dashboard General
![Dashboard General](screenshots/02_dashboard.png)
*Resumen ejecutivo de saldo disponible, balance neto de ingresos vs gastos y tarjetas asociadas.*

#### 🍩 Gastos por Categoría
![Gastos por Categoría](screenshots/03_gastos_categoria.png)
*Gráfica circular interactiva (Donut Chart) con desglose porcentual por categorías.*

#### 💳 Movimientos Recientes
![Movimientos Recientes](screenshots/04_movimientos.png)
*Historial cronológico de transacciones registradas y clasificadas automáticamente.*

---

### 2. Asistente IA, Gastos Hormiga y Estadísticas

#### 🤖 Finly AI Chat
![Finly AI Chat](screenshots/05_chat_ai.png)
*Chatbot financiero interactivo con sugerencias rápidas y modelo de IA conversacional.*

#### 🐜 Gastos Hormiga & Proyección
![Gastos Hormiga](screenshots/06_gastos_hormiga.png)
*Detección de micro-gastos diarios con proyecciones estimadas a nivel mensual ($495) y anual ($5,940).*

#### 📈 Evolución de Gastos
![Evolución de Gastos](screenshots/07_estadisticas_evolucion.png)
*Gráfica de líneas interactiva con distribución de movimientos y evolución temporal.*

#### 🏪 Top Comercios
![Top Comercios](screenshots/08_top_comercios.png)
*Ranking de establecimientos y comercios con mayor impacto presupuestal.*

---

## 🚀 Características Principales

* 📊 **Dashboard Financiero**: Resumen en tiempo real de balance total, ingresos, gastos y salud financiera.
* 🤖 **Finly AI Assistant**: Chatbot financiero interactivo con personalidad configurable (Coach, Amigable, Sarcástico, Serio) para dar consejos de ahorro y finanzas.
* 📄 **Carga de Estados de Cuenta (PDF)**: Procesamiento asíncrono Multipart para extraer movimientos de tarjetas de débito y crédito.
* 🐜 **Detección de Gastos Hormiga**: Algoritmo que calcula el impacto mensual ($495) y proyectado a un año ($5,940) de los micro-gastos.
* 📈 **Estadísticas e Informes**: Gráficas interactivas de evolución temporal de gastos y ranking de establecimientos con mayor impacto presupuestal.
* 💳 **Gestión de Cuentas y Tarjetas**: Listado organizado de periodos, saldos finales y fechas de corte.
* 🧮 **Calculadora Financiera**: Herramientas interactivas para simulación de ahorro e interés.

---

## 🛠️ Tech Stack & Arquitectura

* **Lenguaje**: Kotlin 2.0.21
* **UI Framework**: Jetpack Compose (BOM 2024.09.00) + Material Design 3
* **Navegación**: Jetpack Navigation Compose
* **Arquitectura**: MVVM (Model-View-ViewModel) + Unidirectional Data Flow (UDF)
* **Concurrencia**: Kotlin Coroutines (`viewModelScope`, `Dispatchers.IO`)
* **Networking**: Retrofit 2.11.0 + Gson + OkHttp 4 (Multipart upload support)
* **Backend Integration**: n8n Serverless Workflow Engine (AI LLM & Database Integration)
* **Android Target**: SDK 35 (Android 15) | Min SDK 24

---

## ⚙️ Backend, IA & Base de Datos

* 🤖 **Flujos de Automatización n8n**: Flujo completo de orquestación con LangChain y modelo LLM Ollama (`qwen2.5:7b`) disponible en [workflow-finly.json](./workflow-finly.json).
* 🗄️ **Base de Datos PostgreSQL**: Esquema relacional DDL completo con tablas de usuarios, personalidades de IA, transacciones y estados de cuenta disponible en [database/schema.sql](./database/schema.sql).

---

## ⚙️ Configuración e Instalación

1. Clona este repositorio:
   ```bash
   git clone https://github.com/tu-usuario/Finly.git
   ```
2. Abre el proyecto en **Android Studio Ladybug (o superior)**.
3. Sincroniza las dependencias con Gradle.
4. Ajusta la dirección de tu API o red local en [RetrofitClient.kt](app/src/main/java/com/example/finly/network/RetrofitClient.kt).
5. Ejecuta la aplicación en un emulador o dispositivo físico con Android 7.0 (API 24) o superior.

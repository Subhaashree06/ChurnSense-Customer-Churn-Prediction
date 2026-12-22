# ChurnSense: An Intelligent Customer Behaviour Analysis, Churn Prediction and Retention Recommendation System Using Machine Learning

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Weka ML](https://img.shields.io/badge/Weka%20ML-3.8.6-blue.svg)](https://www.cs.waikato.ac.nz/ml/weka/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple.svg)](https://getbootstrap.com/)
[![Chart.js](https://img.shields.io/badge/Chart.js-4.4-yellow.svg)](https://www.chartjs.org/)

---

## 📋 Executive Overview

**ChurnSense** is an enterprise-grade web application built to identify at-risk customers, predict churn likelihood with high precision using machine learning algorithms (Logistic Regression, Decision Tree J48, and Random Forest), uncover explainable churn drivers, and deliver personalized retention strategies (discounts, loyalty perks, and priority concierge support).

The application is modeled on the **IBM Telco Customer Churn** framework and addresses the four core operational modules:

```
                       CUSTOMER DATA (CSV / Profile)
                                     │
                                     ▼
                ┌─────────────────────────────────────────┐
                │  MODULE 1: CUSTOMER DATA MANAGEMENT     │
                │         & BEHAVIOUR ANALYSIS            │
                └────────────────────┬────────────────────┘
                                     │
                                     ▼
                ┌─────────────────────────────────────────┐
                │  MODULE 2: INTELLIGENT CHURN PREDICTION │
                │          ENGINE (WEKA ML)               │
                └────────────────────┬────────────────────┘
                                     │
                                     ▼
                ┌─────────────────────────────────────────┐
                │  MODULE 3: EXPLAINABLE RISK & RETENTION │
                │         RECOMMENDATION ENGINE           │
                └────────────────────┬────────────────────┘
                                     │
                                     ▼
                ┌─────────────────────────────────────────┐
                │  MODULE 4: INTEGRATED CUSTOMER          │
                │     ANALYTICS & PREDICTION DASHBOARD    │
                └─────────────────────────────────────────┘
```

---

## 🧩 4 Major Modules

### Module 1: Customer Data Management and Behaviour Analysis
- **Customer Registration & Profile Management**: Complete 360-degree customer profiles capturing demographics (gender, senior citizen, partner, dependents), subscribed services (phone, fiber optic/DSL internet, online security, tech support, streaming), billing, and customer satisfaction friction.
- **CSV Dataset Ingestion**: Upload IBM Telco Customer Churn CSV files or standard datasets with dynamic header mapping, automated missing value remediation, and validation.
- **Usage & Payment Analytics**: Multi-variable tracking of subscription duration (tenure), contract types (Month-to-month, One year, Two year), payment methods (Electronic check, Credit card, Bank transfer, Mailed check), and monthly expenditure vs. total lifetime spend.
- **Subscription Duration & Complaints Analysis**: Correlates customer service complaints with churn propensity, highlighting inflection points where service friction triggers cancellations.
- **Behaviour Trends Identification**: Evaluates retention rates across tenure cohorts, service tiers, and contract types.

### Module 2: Intelligent Customer Churn Prediction Engine
- **Machine Learning Algorithms (Weka Core)**:
  - **Logistic Regression** (`weka.classifiers.functions.Logistic`): Probabilistic baseline modeling.
  - **Decision Tree (J48)** (`weka.classifiers.trees.J48`): High explainability, rule-based hierarchical decision path.
  - **Random Forest** (`weka.classifiers.trees.RandomForest`): Ensemble method providing superior generalization and predictive accuracy.
- **Model Training & Cross-Validation**: Stratified 10-Fold Cross-Validation on historical customer data.
- **Comprehensive Evaluation Metrics**:
  - **Accuracy (%)**
  - **Precision (%)**
  - **Recall (%)**
  - **F1-Score (%)**
  - **Area Under ROC Curve (ROC-AUC)**
  - **Confusion Matrix** (True Positives, False Positives, True Negatives, False Negatives)
- **Probabilistic Churn Scoring**: Predicts likelihood to leave (`Yes` / `No`) and calculates continuous probability ($0.0\%$ to $100.0\%$).
- **Interactive Live Simulation Sandbox**: Real-time slider and parameter form to test arbitrary customer profiles with instant Weka inference.

### Module 3: Explainable Risk Classification & Retention Recommendation
- **Risk Categorization**:
  - **Low Risk**: Churn Probability $< 35\%$
  - **Medium Risk**: $35\% \le$ Churn Probability $< 70\%$
  - **High Risk**: Churn Probability $\ge 70\%$
- **Explainability Diagnostic**: Transparent natural language explanation identifying primary drivers (e.g., month-to-month flexibility, unresolved complaints, fiber connection without tech support, payment method friction).
- **Personalized Retention Strategies**:
  - **Discounts**: Up to $25\%$ contract renewal discounts and instant complaint bill credits.
  - **Loyalty Benefits**: Free bandwidth speed boosts (+100 Mbps), complimentary streaming bundles, and loyalty club bonus points.
  - **Priority Support**: Dedicated Senior Concierge, 1-hour ticket SLA, and executive callback desk.
- **Retention Action Board**: Track intervention statuses (`RECOMMENDED`, `OFFER_EXTENDED`, `ACCEPTED`, `DECLINED`, `RETAINED`).

### Module 4: Integrated Customer Analytics & Prediction Dashboard
- **Executive KPI Cards**: Total Customers, Historical Churn Rate, Retained Loyalty Base, High-Risk Accounts, Average Churn Probability, and Average Monthly Spend.
- **Interactive Visualizations (Chart.js)**:
  - Customer Risk Classification Distribution (Doughnut Chart).
  - ML Model Performance Benchmark comparison across all 4 metrics (Grouped Bar Chart).
  - Churn Rate by Contract Commitment (Bar Chart).
  - Churn Impact by Customer Complaint Frequency (Line/Trend Chart).
  - Spending Distribution by Customer Tenure Bands (Bar Chart).
- **High-Risk Priority Watchlist**: Quick-action monitoring table.
- **Downloadable & Printable Reports**:
  - Raw Customer & Prediction Dataset CSV Export.
  - Executive Briefing Dossier with print and PDF formatting (`@media print` optimized).

---

## 🛠️ Technology Stack

| Component | Technology | Version | Description |
|---|---|---|---|
| **Language** | Java | 21 (LTS) | Modern Java runtime |
| **Backend Framework** | Spring Boot | 3.2.3 | REST API, Spring Data JPA, MVC |
| **Machine Learning** | Weka | 3.8.6 | Logistic Regression, Decision Tree J48, Random Forest |
| **Database** | MySQL / H2 | MySQL 8.0 / H2 | JPA/Hibernate, auto-schema migration |
| **Data Processing** | Apache Commons CSV | 1.10.0 | High-performance CSV parser & exporter |
| **Frontend UI** | HTML5, CSS3, JavaScript | ES6+ | Responsive corporate dashboard |
| **CSS Framework** | Bootstrap | 5.3.2 | Modern responsive grid & UI components |
| **Visualization** | Chart.js | 4.4.1 | Dynamic interactive charts & graphs |
| **Icons** | FontAwesome | 6.5.1 | Vector iconography |
| **Benchmark Dataset** | IBM Telco Customer Churn | - | Telecom customer behavior benchmark |

---

## 🚀 How to Run the Web Application

### Prerequisites
- **Java 21** or later installed (`java -version`).
- Port **8085** available (or customize in `application.properties`).

### Method 1: Instant 1-Click Launch (Recommended)
Run the pre-compiled standalone Spring Boot JAR:

```powershell
cd C:\Users\subha\.gemini\antigravity\scratch\churnsense
java -jar target/churnsense-app-1.0.0.jar
```

Once started, open your web browser and navigate to:
👉 **[http://localhost:8085](http://localhost:8085)**

*(The application automatically boots up with 350 seeded IBM Telco records and pre-trained Weka models on first launch!)*

### Method 2: Build & Run with Maven
```powershell
cd C:\Users\subha\.gemini\antigravity\scratch\churnsense
.\.tools\maven\bin\mvn.cmd spring-boot:run
```

---

## 🗄️ Database Configuration (MySQL & H2)

### Out-of-the-box (Default H2 Mode)
ChurnSense runs immediately without needing any database installation using an embedded file-backed database (`./data/churnsense_db.mv.db`).
- H2 Console is enabled at: `http://localhost:8085/h2-console`
- JDBC URL: `jdbc:h2:file:./data/churnsense_db` | User: `sa` | Password: *(blank)*

### Switching to MySQL
To connect your local MySQL Server:
1. Ensure MySQL Server is running (`MySQL80` service).
2. Open `src/main/resources/application.properties` (or run with `-Dspring.profiles.active=mysql`).
3. Set your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/churnsense_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update
```
4. Re-run `java -jar target/churnsense-app-1.0.0.jar`. Hibernate will automatically create and update all tables.
*(A reference SQL script is also provided in `src/main/resources/data/schema-mysql.sql`).*

---

## 🌐 Web Application Endpoints

| URL Route | Module | Purpose |
|---|---|---|
| `/` or `/dashboard` | Module 4 | Executive Analytics & Churn Prediction Dashboard |
| `/customers` | Module 1 | Customer Data Management, filtering, search & pagination |
| `/customers/new` | Module 1 | Customer registration & profile creation form |
| `/customers/{id}` | Module 1 & 3 | Customer 360 profile, spending patterns & risk diagnosis |
| `/customers/upload` | Module 1 | Upload customer CSV dataset |
| `/customers/seed` | Module 1 | 1-Click seed 200 IBM Telco benchmark records |
| `/customers/export` | Module 1 | Export full customer dataset with ML predictions to CSV |
| `/prediction` | Module 2 | Machine Learning Model Benchmarks & Interactive Simulator |
| `/prediction/train` | Module 2 | Retrain & cross-validate Logistic Regression, J48, Random Forest |
| `/prediction/batch` | Module 2 | Batch predict entire customer base |
| `/prediction/simulate` | Module 2 | Live real-time Weka inference API |
| `/retention` | Module 3 | Explainable Risk Classification & Retention Command Center |
| `/retention/action/update-status` | Module 3 | Update retention outreach status (Offered, Accepted, Retained) |
| `/reports` | Module 4 | Integrated Analytics Reports & Data Export Hub |
| `/reports/print` | Module 4 | Printable / PDF Executive Briefing Dossier |

---

## 📂 Project Directory Structure

```
C:\Users\subha\.gemini\antigravity\scratch\churnsense\
├── pom.xml                                # Maven build specification with Weka & Spring Boot
├── README.md                              # Complete system documentation
├── target\                                # Packaged executable JAR
│   └── churnsense-app-1.0.0.jar           # Self-contained runnable application
└── src\main\
    ├── java\com\churnsense\
    │   ├── ChurnSenseApplication.java     # Spring Boot application entry point
    │   ├── config\
    │   │   └── DataInitializer.java       # Automatic benchmark seeder & model trainer
    │   ├── model\
    │   │   ├── Customer.java              # Customer profile & usage entity
    │   │   ├── ModelMetrics.java          # ML evaluation benchmark entity
    │   │   ├── RetentionAction.java       # Retention strategy tracking entity
    │   │   └── RiskLevel.java             # Risk classification enum (LOW, MEDIUM, HIGH)
    │   ├── repository\
    │   │   ├── CustomerRepository.java
    │   │   ├── ModelMetricsRepository.java
    │   │   └── RetentionActionRepository.java
    │   ├── service\
    │   │   ├── BehaviourAnalysisService.java        # Spending & complaints correlation analysis
    │   │   ├── CustomerService.java                 # CRUD & dashboard KPI calculations
    │   │   ├── DataImportExportService.java         # CSV parser, exporter & IBM Telco seeder
    │   │   ├── ExplainabilityAndRetentionService.java # Churn driver attribution & retention rules
    │   │   └── MachineLearningService.java          # Weka Logistic, J48, Random Forest engine
    │   └── controller\
    │       ├── CustomerController.java
    │       ├── DashboardController.java
    │       ├── PredictionController.java
    │       ├── ReportController.java
    │       └── RetentionController.java
    └── resources\
        ├── application.properties         # Main application configuration (port 8085, H2)
        ├── application-mysql.properties   # MySQL profile configuration
        ├── data\
        │   ├── schema-mysql.sql           # MySQL DDL table creation script
        │   └── sample_telco_churn_upload.csv # Sample CSV dataset for testing file upload
        ├── static\css\custom.css          # Modern corporate dark/glassmorphic styling
        └── templates\
            ├── fragments\                 # Reusable navbar, footer & modal fragments
            ├── dashboard.html             # Module 4 Dashboard
            ├── customers.html             # Module 1 Customer Management
            ├── customer-detail.html       # Customer 360 & Explainable Risk View
            ├── customer-form.html         # Add/Edit Customer View
            ├── prediction.html            # Module 2 ML Benchmarking & Live Simulator
            ├── retention.html             # Module 3 Retention Command Center
            ├── reports.html               # Module 4 Report Exports
            └── print-report.html          # Executive Printable / PDF Dossier
```

---

## 🏆 Summary of Features Built
- ✅ **Module 1**: Profile registration, CSV import with automated parsing, usage and payment analytics, complaints and subscription duration correlation, and customer trend tracking.
- ✅ **Module 2**: Full Weka implementation of **Logistic Regression**, **Decision Tree (J48)**, and **Random Forest**, with 10-fold cross-validation, Accuracy, Precision, Recall, F1-Score, ROC-AUC, confusion matrices, and interactive real-time simulator.
- ✅ **Module 3**: 3-tier risk classification (Low, Medium, High), transparent factor attribution explanations (why a customer may leave), and personalized retention packages (discounts, loyalty benefits, priority support).
- ✅ **Module 4**: Rich Chart.js analytics dashboard, KPI counters, retention trends, downloadable CSV data reports, and printable executive PDF briefings.

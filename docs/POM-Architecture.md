# FinPay POM Architecture Documentation

## Overview

The FinPay project uses a multi-module Maven structure with a hierarchical POM (Project Object Model) configuration. This document explains how the POM hierarchy works, which is the parent POM, and why FinPay is configured as the parent for all child modules.

---

## POM Hierarchy Structure

```
Spring Boot Parent (External)
    ↓
FinPay Parent (Root pom.xml)
    ↓
├── Infrastructure Modules
│   ├── eureka-server
│   ├── config-server
│   └── api-gateway
├── Service Modules
│   ├── auth-service
│   ├── customer-service
│   ├── account-service
│   ├── payment-service
│   ├── settlement-service
│   └── notification-service
└── Common Library
    └── common-library
```

---

## 1. What is the Parent POM?

### Root Parent POM: Spring Boot Parent
The top-level parent is the external Spring Boot parent POM:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.4</version>
    <relativePath/>
</parent>
```

**Location:** External (Maven Central)
**Purpose:** Provides Spring Boot's dependency management, plugin configurations, and default settings.

### Project Parent POM: FinPay
The FinPay parent POM is located at the root of the project:

```xml
<groupId>com.finpay</groupId>
<artifactId>finpay</artifactId>
<version>1.0.0-SNAPSHOT</version>
<packaging>pom</packaging>
```

**Location:** `C:\Users\ariprasath\Desktop\PROJECT- FINtech\finpay-main\finpay\pom.xml`
**Packaging Type:** `pom` (This is an aggregator project, not a deployable artifact)
**Modules:** 9 modules total (3 infrastructure + 6 services + 1 common library)

---

## 2. Why FinPay as the Parent?

### Reason 1: Centralized Configuration Management

The FinPay parent POM defines global properties that all child modules inherit:

```xml
<properties>
    <java.version>21</java.version>
    <spring-cloud.version>2025.0.0</spring-cloud.version>
</properties>
```

**Benefits:**
- All modules automatically use Java 21 without specifying it individually
- All modules use the same Spring Cloud version (2025.0.0)
- Single source of truth for version numbers
- Easy to upgrade versions globally by changing one file

### Reason 2: Dependency Management (BOM Import)

The parent POM imports the Spring Cloud Bill of Materials (BOM):

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**Benefits:**
- Child modules don't need to specify Spring Cloud dependency versions
- Ensures compatibility between Spring Cloud components
- Prevents version conflicts between different Spring Cloud libraries
- Example: In auth-service, you can add:
  ```xml
  <dependency>
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
      <!-- No version needed - inherited from parent -->
  </dependency>
  ```

### Reason 3: Module Aggregation

The parent POM defines all modules in the project:

```xml
<modules>
    <module>infrastructure/eureka-server</module>
    <module>infrastructure/config-server</module>
    <module>infrastructure/api-gateway</module>
    <module>services/customer-service</module>
    <module>services/account-service</module>
    <module>services/payment-service</module>
    <module>services/settlement-service</module>
    <module>services/notification-service</module>
    <module>services/auth-service</module>
    <module>common-library</module>
</modules>
```

**Benefits:**
- Building the parent builds all modules in the correct order
- Maven automatically handles module dependencies
- Single command (`mvn clean install` at root) builds the entire project
- Ensures all modules are built together as a cohesive unit

### Reason 4: Inheritance Chain

The inheritance chain provides a cascading configuration:

```
Spring Boot Parent (3.5.4)
    ↓ Inherits: Spring Boot versions, plugins, default configurations
FinPay Parent (1.0.0-SNAPSHOT)
    ↓ Inherits: Java 21, Spring Cloud 2025.0.0, module definitions
Child Modules (e.g., auth-service)
    ↓ Inherits: All of the above + their own specific dependencies
```

**Benefits:**
- Child modules get Spring Boot's dependency management through the chain
- Child modules get FinPay's custom configurations
- Reduces duplication in child POMs
- Maintains consistency across all services

---

## 3. How Child Modules Reference the Parent

### Example: auth-service/pom.xml

```xml
<parent>
    <groupId>com.finpay</groupId>
    <artifactId>finpay</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <relativePath>../../pom.xml</relativePath>
</parent>

<artifactId>auth-service</artifactId>
```

**Key Points:**
- `<relativePath>` tells Maven where to find the parent POM
- The groupId, artifactId, and version must match the parent exactly
- The child inherits everything from the parent

### Example: eureka-server/pom.xml

```xml
<parent>
    <groupId>com.finpay</groupId>
    <artifactId>finpay</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <relativePath>../../pom.xml</relativePath>
</parent>

<artifactId>eureka-server</artifactId>
```

### Example: common-library/pom.xml

```xml
<parent>
    <groupId>com.finpay</groupId>
    <artifactId>finpay</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>

<artifactId>common-library</artifactId>
<packaging>jar</packaging>
```

---

## 4. What Each Child Module Inherits

When a module declares FinPay as its parent, it automatically inherits:

### From Spring Boot Parent (via FinPay):
- Spring Boot dependency versions (starter-web, starter-data-jpa, etc.)
- Spring Boot Maven plugin configuration
- Default compiler settings
- Resource filtering
- Test framework configurations

### From FinPay Parent:
- Java version (21)
- Spring Cloud version (2025.0.0)
- Spring Cloud dependency management (BOM)
- Module build order
- Common properties

### What Child Modules Still Need to Define:
- Their own `<artifactId>` (unique identifier)
- Their specific dependencies (service-specific libraries)
- Their specific build plugins (if different from defaults)

---

## 5. Benefits of This Architecture

### For Developers:
1. **Simplified POMs**: Child POMs are much smaller and cleaner
2. **No Version Conflicts**: Centralized version management prevents conflicts
3. **Easy Upgrades**: Update Spring Boot or Cloud versions in one place
4. **Consistent Builds**: All modules build the same way
5. **Clear Structure**: Module hierarchy is explicitly defined

### For the Project:
1. **Maintainability**: Changes to common configurations affect all modules
2. **Scalability**: Easy to add new modules by adding to the `<modules>` list
3. **Reliability**: Tested dependency combinations through BOMs
4. **Standardization**: All services follow the same patterns

### Example: Adding a New Service

To add a new `transaction-service`:

1. Create the module directory: `services/transaction-service`
2. Create its `pom.xml` with FinPay as parent:
   ```xml
   <parent>
       <groupId>com.finpay</groupId>
       <artifactId>finpay</artifactId>
       <version>1.0.0-SNAPSHOT</version>
       <relativePath>../../pom.xml</relativePath>
   </parent>
   <artifactId>transaction-service</artifactId>
   ```
3. Add to parent's `<modules>` list:
   ```xml
   <module>services/transaction-service</module>
   ```
4. The new service automatically inherits all configurations!

---

## 6. Build Process

### Building the Entire Project:
```bash
mvn clean install
```
This builds all modules in the order defined by dependencies.

### Building a Specific Module:
```bash
cd services/auth-service
mvn clean install
```
This builds only the auth-service (and its dependencies).

### Building from Root with Specific Module:
```bash
mvn clean install -pl services/auth-service
```
This builds only auth-service from the root directory.

---

## 7. Dependency Resolution Flow

When Maven resolves dependencies for a child module:

1. **Check child POM**: Look for explicit dependency declarations
2. **Check FinPay parent**: Look in `<dependencyManagement>` for versions
3. **Check Spring Boot parent**: Look for Spring Boot managed versions
4. **Check Spring Cloud BOM**: Look for Spring Cloud managed versions
5. **Apply**: Use the highest precedence version found

---

## 8. Common Pitfalls and Solutions

### Pitfall 1: Version Conflicts
**Problem:** Two dependencies require different versions of the same library.

**Solution:** The parent's `<dependencyManagement>` resolves this by specifying a single version.

### Pitfall 2: Module Not Found
**Problem:** Maven can't find a sibling module.

**Solution:** Ensure the module is listed in the parent's `<modules>` section and the `<relativePath>` is correct.

### Pitfall 3: Inherited Plugin Not Working
**Problem:** A plugin configuration from parent isn't applied.

**Solution:** Check if the child has overridden the plugin configuration. Child configurations take precedence.

---

## 9. Summary

The FinPay parent POM serves as the central coordination point for the entire microservices project. It:

- **Acts as an aggregator** defining all project modules
- **Provides centralized configuration** for Java version, Spring Cloud version
- **Manages dependencies** through BOM imports to prevent conflicts
- **Enables inheritance** so child modules get consistent configurations
- **Simplifies maintenance** by keeping common settings in one place

This architecture is a best practice for multi-module Maven projects, especially microservices, where consistency and maintainability are critical.

---

## 10. File Locations

- **Root Parent POM:** `pom.xml`
- **Service POMs:** `services/{service-name}/pom.xml`
- **Infrastructure POMs:** `infrastructure/{component}/pom.xml`
- **Common Library POM:** `common-library/pom.xml`

---

**Document Version:** 1.0  
**Last Updated:** December 2026  
**Project:** FinPay Microservices Platform

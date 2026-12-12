<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.mtexpense</groupId>
    <artifactId>mtexpense-android</artifactId>
    <version>1.0.0</version>
    <packaging>apk</packaging>

    <name>MTExpense - Personal Expense Management</name>
    <description>Hệ thống quản lý chi tiêu cá nhân trên Android sử dụng Java, SQLite và mô hình MVVM</description>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <java.version>11</java.version>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>

        <!-- Phiên bản các thư viện -->
        <android.platform.version>34</android.platform.version>
        <androidx.appcompat.version>1.6.1</androidx.appcompat.version>
        <androidx.lifecycle.version>2.7.0</androidx.lifecycle.version>
        <material.version>1.11.0</material.version>
        <opencsv.version>5.9</opencsv.version>
        <poi.version>5.2.5</poi.version>
        <mpandroidchart.version>v3.1.0</mpandroidchart.version>
        <junit.version>4.13.2</junit.version>
    </properties>

    <repositories>
        <!-- Kho lưu trữ Google cho các thư viện AndroidX và Material -->
        <repository>
            <id>google</id>
            <url>https://maven.google.com</url>
        </repository>
        <!-- Kho lưu trữ JitPack cho MPAndroidChart -->
        <repository>
            <id>jitpack.io</id>
            <url>https://jitpack.io</url>
        </repository>
    </repositories>

    <dependencies>
        <!-- 1. AndroidX AppCompat & Material Design (UI) -->
        <dependency>
            <groupId>androidx.appcompat</groupId>
            <artifactId>appcompat</artifactId>
            <version>${androidx.appcompat.version}</version>
            <type>aar</type>
        </dependency>
        <dependency>
            <groupId>com.google.android.material</groupId>
            <artifactId>material</artifactId>
            <version>${material.version}</version>
            <type>aar</type>
        </dependency>

        <!-- 2. AndroidX Lifecycle: ViewModel & LiveData (Mô hình MVVM) -->
        <dependency>
            <groupId>androidx.lifecycle</groupId>
            <artifactId>lifecycle-viewmodel</artifactId>
            <version>${androidx.lifecycle.version}</version>
            <type>aar</type>
        </dependency>
        <dependency>
            <groupId>androidx.lifecycle</groupId>
            <artifactId>lifecycle-livedata</artifactId>
            <version>${androidx.lifecycle.version}</version>
            <type>aar</type>
        </dependency>

        <!-- 3. Biểu đồ thống kê (MPAndroidChart) -->
        <dependency>
            <groupId>com.github.PhilJay</groupId>
            <artifactId>MPAndroidChart</artifactId>
            <version>${mpandroidchart.version}</version>
            <type>aar</type>
        </dependency>

        <!-- 4. Xuất báo cáo CSV (OpenCSV) -->
        <dependency>
            <groupId>com.opencsv</groupId>
            <artifactId>opencsv</artifactId>
            <version>${opencsv.version}</version>
        </dependency>

        <!-- 5. Xuất báo cáo Excel .xlsx (Apache POI) -->
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi</artifactId>
            <version>${poi.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>${poi.version}</version>
        </dependency>

        <!-- 6. Kiểm thử đơn vị (JUnit) -->
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <sourceDirectory>src/main/java</sourceDirectory>
        <plugins>
            <!-- Plugin biên dịch Java -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>${java.version}</source>
                    <target>${java.version}</target>
                </configuration>
            </plugin>

            <!-- Plugin đóng gói ứng dụng Android ra file .apk -->
            <plugin>
                <groupId>com.simpligility.maven.plugins</groupId>
                <artifactId>android-maven-plugin</artifactId>
                <version>4.6.0</version>
                <extensions>true</extensions>
                <configuration>
                    <sdk>
                        <platform>${android.platform.version}</platform>
                    </sdk>
                    <undeployBeforeDeploy>true</undeployBeforeDeploy>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
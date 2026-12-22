# Library Management System

A Java object-oriented console application. It separates the console interface,
library business rules, domain models, and file persistence into individual
classes. It uses only the Java standard library.

## Requirements

- JDK 8 or later
- Maven 3.6+ (optional; direct `javac` commands are also provided)

## Project layout

```text
src/main/java/library/
  Book.java                  Book data and validation
  Member.java                Member data and validation
  Loan.java                  Loan dates and IDs
  LibraryService.java        Library operations and business rules
  LibraryDataStore.java      Local file loading and saving
  LibraryManagementSystem.java Console menu and user interaction
pom.xml                      Maven project configuration
data/library-data.tsv         Created automatically when data is saved
```

## Build and run with Maven

```text
mvn package
java -jar target/library-management-system-1.0.0.jar
```

## Build and run with the JDK only

From the project directory:

```text
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem src\main\java -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out library.LibraryManagementSystem
```

## Features

- Add books with title, author, ISBN, and copy count
- Register members and assign member IDs
- List books and search by title, author, or ISBN
- Borrow and return books by book and member ID
- Track availability, active loans, and 14-day due dates
- Save records between runs in `data/library-data.tsv`

The TSV data format is compatible with the earlier single-file version of this
application, so an existing `data/library-data.tsv` can be reused.

# Library Management System - SOLID Principles Refactoring

A Java-based Library Management System refactored from an unrefactored monolithic design (Phase 1) into a clean, modular, and maintainable SOLID-compliant architecture (Phase 2). This project was developed as a group assignment for ICT 431-2: Object Oriented Design Patterns and Principles at Uva Wellassa University of Sri Lanka.

## Project Overview

The system manages core library operations including:

Book Management: Regular borrowable books and read-only reference books (CRUD operations).

Member Management: Student, Faculty, and Guest members (CRUD operations).

Loan Management: Issuing books with customizable loan periods, returning books, and automatic overdue fine calculation.

Notifications & Reports: Sending email notifications and generating system reports.

Local Persistence: Saving and loading records in the data/ directory (books.txt, members.txt, loans.txt).

## Phase 1 vs. Phase 2 Summary

Phase 1 (Before SOLID): All responsibilities—CRUD, loans, fines, file I/O, reporting, and notifications—were tightly coupled inside a single LibraryManager class with hardcoded if-else rules, a bloated LibraryActions interface, and ReferenceBook throwing UnsupportedOperationException.

Phase 2 (After SOLID): Separated into 17 clean, single-purpose Java classes and interfaces following all five SOLID principles without losing any functionality.

# How to Run the Project

## Clone the repository:
```bash 
git clone https://github.com/your-username/your-repo-name.git
```

## Navigate to the Phase 2 source folder:
```bash
cd your-repo-name/LibraryManagementSystem After SOlid/src
```

## Run the application:
```bash
java Main
```

## Technologies Used
Language: Java (JDK 8+)

GUI Framework: Java Swing

Storage: Local Text File Persistence (data/)

Diagrams: draw.io (UML Class Diagrams)


# UML Class Diagrams
### before Apply SOLID Diagram
<img width="700" height="800" alt="before SOLID Diagram" src="https://github.com/user-attachments/assets/635082b0-3acb-40de-be48-5db32456e700" />

### After Apply SOLID Diagram
<img width="700" height="800" alt="after SOLID" src="https://github.com/user-attachments/assets/f2bb8037-fdaa-4112-b541-d7ea17851218" />



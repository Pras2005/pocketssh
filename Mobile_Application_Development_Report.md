# Mobile Application Development Report

## PocketSSH: Android-Based Secure SSH Client

**Submitted By:** Prasad Chatur Desale  
**Roll No.:** 20  
**Class:** TY A  
**Department:** Artificial Intelligence and Data Science  

---

## Certificate Information

This report is submitted as a part of the **Mobile Application Development** project work.  
The project titled **PocketSSH** focuses on the design and development of an Android mobile application for secure remote shell access to computers and servers using the SSH protocol.

---

## Problem Statement

In many practical situations, users need to access their personal computers, servers, lab systems, or development machines remotely. Traditional SSH clients are commonly available on desktop systems, but mobile access is often inconvenient, limited, or designed with excessive complexity. Many mobile solutions either depend on additional backend services, provide cluttered user interfaces, or fail to offer a simple and direct workflow for real-time SSH access.

There is a need for a lightweight and secure Android application that allows users to connect directly from a mobile device to a target machine over SSH using password or key-based authentication. The application should support direct connectivity, provide a usable terminal interface, allow quick access to frequently used hosts, and present the important connection details in a simple and professional manner.

The present project addresses this problem by creating **PocketSSH**, an Android mobile application that provides direct SSH connectivity from the phone to a remote machine without requiring a compulsory backend server.

---

## Objective

The main objectives of this project are as follows:

1. To design and develop an Android application for secure SSH connectivity.
2. To allow direct connection from a mobile device to a laptop, workstation, or server.
3. To support both password authentication and private key authentication.
4. To provide host fingerprint verification for improved connection trust.
5. To create a terminal-oriented interface suitable for quick remote administration tasks.
6. To enable storage of host details for faster repeated access.
7. To apply modern Android development practices using Kotlin and Jetpack Compose.
8. To build a project that demonstrates practical use of networking, UI design, security handling, and mobile application architecture.

---

## Abstract

PocketSSH is an Android-based SSH client developed as a mobile application development project. The application is intended to provide secure remote shell access from a smartphone to a computer or server. The project is built using **Kotlin**, **Jetpack Compose**, and the **JSch** library for SSH communication. The application offers a direct connection model, meaning the Android device connects to the target host over the network without relying on an intermediate backend in normal use.

The application provides a connection form where the user enters the host address, port number, username, authentication method, and credentials. It includes support for password-based login and private key-based login. When provided, the host fingerprint is validated to reduce the chance of connecting to an unintended server. The app also includes a command bar, session output area, and saved host profiles to improve repeated usage.

This project demonstrates the use of mobile networking concepts, SSH security basics, Compose-based UI development, and local state handling on Android. It represents a practical utility application with academic and real-world value.

---

## Introduction

Remote system administration has become an essential part of computing. Developers, students, system administrators, and technical users often need to check logs, inspect files, restart services, or verify system status on another machine. SSH is one of the most widely used protocols for secure remote command execution and shell access.

While laptops and desktops commonly provide mature SSH tools, mobile devices can also serve as useful administration endpoints when a computer is not immediately available. A mobile SSH client can help users perform urgent maintenance tasks, monitor systems, or issue quick commands from anywhere within the permitted network.

The goal of this project is not merely to create a visually attractive application, but to develop a serious utility-focused Android tool. PocketSSH is built around the idea of practical remote access. It offers a direct connection workflow, a focused interface, saved host details, terminal output, and support for common SSH authentication methods.

The project also helps in understanding how Android applications can interact with network services securely while maintaining usability and performance. It brings together frontend design, backend-free networking, local storage, and secure credential handling in one implementation.

---

## Existing System and Need for Proposed System

In the existing scenario, users usually rely on desktop SSH clients or command-line tools. On Android, many available clients provide extra features that may not be necessary for basic academic or administrative use. Some applications are overly cluttered, some rely on subscriptions or cloud-based services, and some do not clearly separate essential security settings from less important UI elements.

The proposed system improves on this by focusing on core SSH functionality:

1. Direct connection from the Android device to the target host.
2. A simplified and terminal-focused user experience.
3. Support for repeated connections through saved host profiles.
4. Optional host fingerprint verification.
5. Local handling of authentication data without mandatory remote sync.

This creates a more appropriate solution for students and technical users who need a compact and understandable SSH mobile client.

---

## Proposed System

The proposed system is an Android application called **PocketSSH**. It is designed as a mobile SSH client that lets users connect securely to remote systems such as personal laptops, lab computers, Raspberry Pi devices, and servers.

The user enters the target host details through the connection screen. Once the connection is initiated, the application creates an SSH session using the JSch library. After successful authentication, a shell channel is opened and the terminal output is displayed in the application interface. The user can then send commands through the command input section.

The proposed system supports:

1. Host/IP and port configuration
2. Username input
3. Password or SSH key authentication
4. Optional host fingerprint comparison
5. Saved host entries
6. Terminal output display
7. Quick commands and shell token shortcuts

This design keeps the application self-contained and practical for mobile use.

---

## Scope of the Project

The scope of this project includes the development of a functional Android SSH client for educational and practical use. The project is limited to direct SSH connectivity and basic terminal interaction.

### Included Scope

1. Android application development using Kotlin
2. Jetpack Compose-based UI
3. SSH connection using JSch
4. Password authentication
5. Private key authentication
6. Host profile saving
7. Terminal session display
8. Local biometric-assisted secret handling in supported flows

### Excluded Scope

1. File transfer using SFTP
2. Multi-device synchronization
3. Team collaboration features
4. Advanced terminal emulation beyond the current basic output handling
5. Full enterprise device management integration

---

## Tools and Technologies Used

The development of PocketSSH uses the following tools and technologies:

### Software Technologies

1. **Kotlin**
   Primary programming language used for Android app development.

2. **Jetpack Compose**
   Modern Android UI toolkit used for declarative interface design.

3. **Android Studio / Gradle Build System**
   Used for project development, dependency management, and packaging.

4. **JSch Library**
   Used for implementing the SSH protocol and opening secure remote shell sessions.

5. **Material 3 Components**
   Used for interface elements such as buttons, cards, input fields, and chips.

### Platform

1. **Android Operating System**
2. **Remote Linux/SSH-enabled host**

---

## System Requirements

### Hardware Requirements

1. Android smartphone
2. Laptop/desktop/server with SSH server enabled
3. Network connectivity through LAN, Wi-Fi, VPN, or routed internet access

### Software Requirements

1. Android OS with internet permission support
2. SSH server on target machine
3. Valid username and password or valid SSH private key

---

## System Architecture

PocketSSH follows a client-side direct connection architecture. There is no compulsory middleware or application backend for normal operation. The mobile application itself acts as the SSH client and communicates directly with the SSH server running on the target machine.

### High-Level Flow

1. User enters connection details in the Android application.
2. The app prepares the authentication data.
3. The app creates an SSH session using JSch.
4. The target machine verifies credentials.
5. On success, a shell channel is opened.
6. The user sends commands and receives terminal output.

### Image Placeholder 1

Insert a system architecture diagram here.

Suggested caption:

**Figure 1: High-Level Architecture of PocketSSH Showing Direct Android-to-Host SSH Connection**

Suggested image placement:

`[Insert architecture diagram image here]`

Example markdown placeholder:

![Figure 1: PocketSSH system architecture placeholder](images/figure1-system-architecture.png)

---

## Application Modules

The application can be divided into the following major modules:

### 1. User Interface Module

This module is responsible for the visual interaction between the user and the application. It includes:

1. Connection form
2. Saved host cards
3. Session log panel
4. Command bar
5. Authentication mode selection

The UI is developed using Jetpack Compose, which simplifies state-driven rendering and modern Android design implementation.

### 2. ViewModel and State Management Module

This module controls the application state and coordinates between UI and backend logic. It updates host details, authentication choices, saved states, terminal lines, and connection status.

### 3. SSH Session Module

This is the core communication module. It uses the JSch library to:

1. Create SSH sessions
2. Apply password or key-based authentication
3. Open shell channels
4. Send commands
5. Receive terminal output

### 4. Host Storage Module

This module manages locally saved host information such as:

1. Host label
2. IP address or domain
3. Port
4. Username
5. Authentication mode
6. Recorded fingerprint value

### 5. Secret Handling Module

This module manages secure storage or retrieval of saved secrets in supported flows and may require biometric confirmation before releasing stored credentials.

---

## Working of the Application

The working of PocketSSH can be explained in step-by-step form:

1. The user opens the application.
2. The application shows saved hosts and a connection form.
3. The user enters the host address, port, username, and selects authentication type.
4. If password mode is selected, the user enters the account password.
5. If SSH key mode is selected, the user pastes the private key material.
6. The user may optionally provide the host fingerprint for verification.
7. The user taps the connect button.
8. The app establishes the SSH session using the supplied details.
9. On successful connection, the terminal panel displays the session information and command output.
10. The user sends commands through the command bar.
11. The output received from the remote machine is shown in the session log.
12. The session can be disconnected when required.

This workflow makes the application easy to understand and practical to operate on mobile devices.

---

## User Interface Description

The project interface is designed around simplicity and operational clarity rather than decoration. The main UI sections are:

### 1. Saved Hosts Section

Displays previously stored machine profiles for quick reuse.

### 2. Connection Section

Allows the user to enter:

1. Name
2. Host/IP
3. Port
4. Username
5. Authentication mode
6. Host fingerprint
7. Password or private key

### 3. Session Log

Displays connection messages, shell input, and command output.

### 4. Command Bar

Allows the user to type commands and quickly insert common shell tokens.

### Image Placeholder 2

Insert an application screenshot here.

Suggested caption:

**Figure 2: PocketSSH Main Interface Showing Connection Form and Session Log**

Suggested image placement:

`[Insert mobile app screenshot here]`

Example markdown placeholder:

![Figure 2: PocketSSH UI screenshot placeholder](images/figure2-app-interface.png)

---

## Security Considerations

Security is a major part of any SSH client. The project includes the following security-related considerations:

1. SSH is used as the secure transport protocol.
2. Password authentication is supported where enabled on the target host.
3. Private key authentication is supported for stronger login methods.
4. Host fingerprint comparison is available when the user provides a trusted fingerprint.
5. Stored secrets can be protected through biometric-assisted access logic in supported cases.
6. Terminal output is handled carefully to maintain a stable display.

Even though this is a student project, it demonstrates the practical importance of authentication, host verification, and controlled local secret handling.

---

## Advantages of the Project

PocketSSH offers several important advantages:

1. Direct device-to-host SSH connectivity
2. No compulsory backend requirement
3. Support for password and key-based authentication
4. Quick reuse of saved hosts
5. Practical terminal interface on mobile
6. Useful for students, developers, and administrators
7. Built using modern Android technologies

---

## Limitations of the Project

Like any academic project, this application also has certain limitations:

1. It is currently focused on terminal access only.
2. Full ANSI terminal emulation is limited.
3. SFTP and file browsing are not included.
4. Key management is not yet integrated with a full Android keychain workflow.
5. The interface is designed for focused use, not for very large terminal sessions.

These limitations also indicate opportunities for future enhancement.

---

## Testing and Validation

Testing of the application can be carried out using the following checks:

1. Verification that the app launches successfully on Android.
2. Verification that host details are accepted correctly.
3. Testing of password-based SSH login.
4. Testing of private key-based SSH login.
5. Testing of invalid username or password handling.
6. Testing of connection failure for unreachable hosts.
7. Testing of host fingerprint matching and mismatch scenarios.
8. Testing of command execution and live output display.
9. Testing of saved host loading behavior.
10. Testing of disconnect functionality.

The project can be validated by connecting to a laptop or Linux machine with SSH enabled and observing correct authentication, terminal access, and command execution behavior.

---

## Future Enhancements

The following enhancements can improve the project in future versions:

1. SFTP file transfer support
2. Better terminal emulation
3. Local key file picker and keychain integration
4. Search and organization of saved hosts
5. Session history and export
6. Dark/light interface customization
7. Clipboard and text selection improvements
8. Multi-profile management
9. Notification support for active sessions
10. Optional synchronization for trusted devices

These features can help transform the student project into a more complete production-grade mobile SSH client.

---

## Outcome of the Project

The project successfully demonstrates the development of a useful Android application for secure remote shell access. PocketSSH shows that a smartphone can act as a practical SSH client for day-to-day technical work. The application provides direct network communication, flexible authentication, saved host management, and a terminal-oriented user experience.

From an academic perspective, the project integrates several important concepts:

1. Mobile UI development
2. Client-server communication
3. Security and authentication
4. Local storage handling
5. Practical problem-solving in Android development

Thus, the project fulfills the intended goal of building a meaningful mobile application with real-world utility.

---

## Conclusion

PocketSSH is a focused Android mobile application developed to provide secure and direct SSH access from a mobile device to remote systems. The project solves the problem of inconvenient mobile remote access by offering a cleaner and more practical approach centered on actual SSH usage rather than unnecessary complexity.

By using Kotlin, Jetpack Compose, and JSch, the application demonstrates modern Android development along with networking and security concepts. It supports password and private key authentication, provides an optional host fingerprint field, and enables terminal interaction with saved host convenience.

The project is a suitable example of a **Mobile Application Development Report** because it combines interface design, secure connectivity, state management, and utility-focused implementation in a single academic project. It is both technically relevant and practically useful.

---

## References

1. Android Developers Documentation
2. Kotlin Programming Documentation
3. Jetpack Compose Documentation
4. JSch Java SSH Library Documentation
5. SSH Protocol and OpenSSH references

---

## Appendix

### Appendix A: Suggested Screenshots to Add

1. Title screen or main home screen of PocketSSH
2. Connection form with password authentication selected
3. Session log after successful connection
4. Saved hosts section

### Appendix B: Suggested Diagram Content

The architecture diagram may contain:

1. Android Phone
2. PocketSSH Application
3. JSch SSH Layer
4. Wi-Fi/LAN/VPN Network
5. Laptop or Linux Server with SSHD

---

## Declaration

I hereby declare that this report titled **PocketSSH: Android-Based Secure SSH Client** is prepared as part of the **Mobile Application Development** project work and is based on the project developed for academic purposes.

**Name:** Prasad Chatur Desale  
**Roll No.:** 20  
**Class:** TY A  
**Department:** Artificial Intelligence and Data Science  


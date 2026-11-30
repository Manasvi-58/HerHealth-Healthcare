# HerHealth – Women's Healthcare Platform

HerHealth is a collaborative academic project for women's healthcare management. This repository is an independently maintained copy/continuation. Original team contributions should be credited accurately; see the project history and contributor records where available.

## Technology Stack

- Java 17
- JavaFX
- Maven
- Firebase Authentication and Firestore
- Groq API and other optional integrations

## Prerequisites

- JDK 17
- Maven 3.8+
- Your own provider accounts and credentials for the integrations you intend to use

## Local setup

1. Clone this repository.
2. Copy `.env.example` to `.env`.
3. Fill in your own API credentials in `.env`. Never commit `.env`.
4. Create your own Firebase project and download its service-account JSON file. Store that file outside this repository and set `FIREBASE_SERVICE_ACCOUNT_PATH` to its absolute path.
5. Configure Firebase Authentication, Firestore, Realtime Database (if used), and Storage as required by the application. Review and deploy restrictive security rules before using real patient data.
6. Configure Cloudinary, Groq, YouTube, Cloudflare, SMS, and Razorpay credentials only for features you intend to run.
7. Build with `mvn clean package`.

## Configuration and security

- All API keys are loaded through `AppConfig` from environment variables or the local `.env` file.
- Firebase service-account JSON must remain outside the repository.
- Use Razorpay test credentials during development.
- Do not commit real patient information, access tokens, private keys, or provider credentials.
- If a credential was ever committed or shared, rotate it at the provider; deleting it from the latest source file is not sufficient.

## Notes

This README documents local configuration only. Some integrations require provider-side setup and may remain unavailable until valid credentials and project settings are supplied.

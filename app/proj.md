# Spotly – AI Development Context

This file provides architectural and structural context for AI assistants working on the Spotly Android project.

The goal is to help the AI generate consistent code aligned with the project's architecture and course requirements.

---

# Project Overview

Spotly is a community-based Android application that allows users to discover and share unique places such as cafés, viewpoints, galleries, workshops, and hidden attractions.

Users can:
- Upload places with images and descriptions
- Browse places shared by other users
- Manage their own posts
- Maintain a user profile

The app is **not a social network like Instagram**.  
The focus is **discovering interesting locations**, not social interactions.

---

# Technology Stack

Android (Kotlin)

Architecture:
- MVVM

Core Components:
- ViewModel
- LiveData
- Repository Pattern
- Room (SQLite)
- Navigation Component (NavGraph)
- SafeArgs
- Fragments
- Material Design Components

Remote Services:
- Firebase Authentication
- Firebase Firestore
- Firebase Storage

Image Handling:
- Picasso or Glide

Networking:
- Retrofit for REST API

---

# High-Level Architecture

The repository decides **when to fetch from network and when to use cache**.

---

# Data Models

Located in `com.example.mobileproject.model`

## User
Represents a registered user in the system.
- `id`: Unique identifier (Firebase UID)
- `name`: Display name
- `profileImageUrl`: URL to profile picture in Storage

## Place
Represents a shared location.
- `id`: Unique identifier
- `title`: Name of the place
- `description`: Details about the place
- `imageUrl`: URL to the place image in Storage
- `category`: Category (e.g., Cafe, Viewpoint)
- `authorId`: ID of the user who posted it
- `createdAt`: Timestamp of creation

---

# Data Sources

## Firebase (Remote Storage)

Firebase is used for **shared data between users**.

Use Firebase when:
- Data must be visible to other users
- Posts must sync across devices
- User authentication is required

Firebase components:

### Authentication
Used for:
- User signup
- User login
- Persistent session
- Logout


### Firestore

Collection structure:
users
- userId
- name
- profileImageUrl

places
- placeId
- title
- description
- imageUrl
- category
- authorId
- createdAt


### Firebase Storage

Used for:
- Place images
- Profile pictures

Flow:
1. Upload image to Storage
2. Get download URL
3. Save URL in Firestore

---

## Local Storage (Room)

Room is used for **offline caching**.

Entities:
- `User`
- `Place`

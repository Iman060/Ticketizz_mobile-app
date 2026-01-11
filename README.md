![Uploading image.png…]()

# Ticketizz 📱

Ticketizz is a modern Android mobile application for discovering, browsing, and purchasing event tickets. The app provides users with an intuitive interface to explore various events, manage their shopping cart, and keep track of purchased tickets.

## 📋 Table of Contents

- [About](#about)
- [Features](#features)
- [Technologies Used](#technologies-used)
- [Project Structure](#project-structure)
- [Screenshots](#screenshots)
- [Getting Started](#getting-started)
- [App Architecture](#app-architecture)
- [Key Components](#key-components)
- [Database Schema](#database-schema)
- [Future Improvements](#future-improvements)

## 🎯 About

Ticketizz is a ticket booking application that allows users to:
- Browse events across multiple categories (Music, Football, Basketball, Theatre, Sports)
- Search and filter events by category or keyword
- View detailed event information
- Add tickets to a shopping cart with quantity selection
- Manage purchased tickets
- Maintain user profiles and authentication

The app follows Material Design principles and provides a smooth, modern user experience.

## ✨ Features

### User Authentication
- **Registration**: Create new user accounts with name, email, and password
- **Login**: Secure user authentication with SQLite database
- **Profile Management**: View user information and logout functionality

### Event Browsing
- **Event Discovery**: Browse all available events in a scrollable list
- **Category Filtering**: Filter events by category (All, Football, Basketball, Music, Theatre, Sports)
- **Search Functionality**: Real-time search by event title or location
- **Event Details**: View comprehensive event information including:
  - Event poster/image
  - Date and time
  - Location
  - Price
  - Description
  - Category

### Shopping Cart
- **Add to Cart**: Add events to cart with customizable quantity
- **Quantity Management**: Increase or decrease ticket quantities
- **Cart View**: View all items in cart with individual and total prices
- **Remove Items**: Remove items from cart
- **Checkout**: Complete purchase process

### My Tickets
- **Ticket Display**: View all purchased tickets in a dedicated section
- **Ticket Types**: Support for multiple ticket types:
  - Event Tickets (with seat information and QR codes)
  - Transport Tickets
- **Ticket Details**: Access detailed information for each ticket

### Navigation
- **Bottom Navigation**: Easy navigation between Home, Tickets, Cart, and Profile sections
- **Fragment-based Architecture**: Smooth transitions between different sections

## 🛠 Technologies Used

- **Language**: Kotlin
- **Platform**: Android
- **Minimum SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 36
- **Database**: SQLite (via SQLiteOpenHelper)
- **UI Framework**: 
  - AndroidX AppCompat
  - Material Design Components
  - ConstraintLayout
  - RecyclerView
- **Architecture**: Activities + Fragments
- **Data Passing**: Parcelable objects
- **Build System**: Gradle (Kotlin DSL)
- **Kotlin Version**: 2.0.21

## 📁 Project Structure

```
app/src/main/
├── java/com/example/ticketizz/
│   ├── adapter/              # RecyclerView adapters
│   │   ├── EventAdapter.kt
│   │   └── TicketAdapter.kt
│   ├── data/                 # Data layer
│   │   ├── CartManager.kt    # Shopping cart management
│   │   ├── DatabaseHelper.kt # SQLite database operations
│   │   └── FakeDataStore.kt  # Dummy event data
│   ├── model/                # Data models
│   │   ├── Models.kt         # Event, User, Ticket, CartItem models
│   │   └── ...
│   ├── ui/                   # UI components
│   │   ├── cart/
│   │   │   └── CartFragment.kt
│   │   ├── home/
│   │   │   └── HomeFragment.kt
│   │   ├── profile/
│   │   │   └── ProfileFragment.kt
│   │   └── tickets/
│   │       └── MyTicketsFragment.kt
│   ├── EventDetailsActivity.kt
│   ├── HomeActivity.kt       # Main activity with bottom navigation
│   ├── LoginActivity.kt
│   ├── MainActivity.kt       # Landing/Welcome screen
│   ├── PurchaseActivity.kt
│   ├── RegisterActivity.kt
│   └── ...
└── res/                      # Resources
    ├── layout/               # XML layouts
    ├── drawable/             # Images and drawables
    └── values/               # Strings, colors, themes
```

## 🏗 App Architecture

### Activities

1. **MainActivity**: Entry point of the app, serves as landing/welcome screen with navigation to Login and Register
2. **LoginActivity**: Handles user authentication
3. **RegisterActivity**: Handles user registration
4. **HomeActivity**: Main activity containing bottom navigation and fragment container
5. **EventDetailsActivity**: Displays detailed information about a selected event
6. **PurchaseActivity**: Allows users to select quantity and add events to cart

### Fragments

1. **HomeFragment**: Displays events list with search and category filtering
2. **CartFragment**: Shows cart items with ability to remove items and checkout
3. **MyTicketsFragment**: Displays user's purchased tickets
4. **ProfileFragment**: Shows user profile information with logout option

### Data Layer

- **DatabaseHelper**: Manages SQLite database for user authentication
- **CartManager**: Singleton object managing shopping cart state
- **FakeDataStore**: Provides dummy event data for demonstration

## 🔑 Key Components

### Models

- **Event**: Represents an event with id, title, date, time, location, description, category, image, and price
- **User**: Represents a user with id, name, email, and password
- **Ticket**: Sealed class for different ticket types
  - **EventTicket**: Extends Ticket with event, seat info, and QR code
  - **TransportTicket**: Extends Ticket with from/to locations and transport type
- **CartItem**: Represents an item in the cart with event and quantity

### Data Management

- **CartManager**: Singleton pattern for managing cart state across the app
- **DatabaseHelper**: SQLiteOpenHelper implementation for user data persistence
- All models implement Parcelable for efficient data passing between activities

## 🗄 Database Schema

### Users Table
```sql
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL
);
```

The database stores user credentials for authentication. User IDs are generated using UUID.

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest version recommended)
- JDK 11 or higher
- Android SDK with API level 24+ installed

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd sdf2-Iman060-1
   ```

2. Open the project in Android Studio

3. Sync Gradle files and wait for dependencies to download

4. Build and run the app on an emulator or physical device:
   - Click "Run" button or press `Shift+F10`
   - Select a device/emulator
   - The app will install and launch

### Running the App

1. Launch the app - you'll see the welcome/landing screen
2. Click "Sign Up" to create a new account or "Sign In" to login
3. After authentication, you'll be taken to the Home screen
4. Browse events, search, filter by category
5. Click on an event to see details
6. Add tickets to cart and checkout
7. View your tickets in the "My Tickets" tab
8. Access your profile in the "Profile" tab

## 🎨 UI/UX Features

- Material Design components for modern look and feel
- Gradient backgrounds for visual appeal
- Smooth fragment transitions
- Intuitive bottom navigation
- Search functionality with real-time filtering
- Category-based filtering for easy event discovery
- Responsive layouts using ConstraintLayout

## 🔮 Future Improvements

- [ ] Integrate real payment gateway
- [ ] Add QR code generation and scanning
- [ ] Implement push notifications for event updates
- [ ] Add favorite/bookmark functionality
- [ ] Implement event recommendations based on user preferences
- [ ] Add event reviews and ratings
- [ ] Integrate with backend API for real-time data
- [ ] Add social media login options (Google, Facebook)
- [ ] Implement password hashing for security
- [ ] Add event calendar integration
- [ ] Implement ticket sharing functionality
- [ ] Add dark mode support
- [ ] Improve offline data persistence
- [ ] Add image caching for better performance

## 📝 Notes

- The app currently uses dummy data (FakeDataStore) for events
- User passwords are stored in plain text (not recommended for production)
- Shopping cart is stored in memory (CartManager) and will be cleared when app restarts
- Ticket purchase creates dummy tickets for demonstration purposes

## 👤 Author

**Iman**

## 📄 License

This project is developed for educational purposes.

---

**Ticketizz** - Discover and buy tickets instantly! 🎫


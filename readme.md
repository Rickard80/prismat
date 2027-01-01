# Prismat

**Prismat** är en Android-app byggd i Jetpack Compose som samlar, visar och hjälper dig hålla koll på de bästa rabatterna från dina favoritbutiker (just nu Willys).

---

## Funktioner & Egenskaper

### 🔍 Vyer
Längst ner i appen hittar du den interaktiva navigationsraden med tre huvudsakliga vy-lägen:

- 📋 **Alla rabatter (`ALL`)**: Visar hela listan över aktuella rabatter och erbjudanden.
- ✏️ **Inköpslista (`SELECTED`)**: Din valda inköpslista. Klicka på ett rabattkort för att välja/avmarkera varor du vill handla.
- ⭐ **Bevakningslista (`WATCHLIST`)**: Visar automatiskt alla rabatter som matchar dina sparade **bevakade ord**.

---

### 🎨 Animationer & Visuell Feedback
- **"Flying Card"-animation**: Vid sparade rabatter flyger en miniatyr av kortet i en bågformad bana över skärmen och swoopar ner i filterknappen.
- **Dynamisk knappanimation ("Gulp/Bounce")**: Filterknapparna har en elastisk "gulp"-animation som sväller och studsar när ett flygande kort landar i knappen.
- **Svep-gest (Swipe-to-Watchlist)**: Svep ett rabattkort åt vänster och rabatten flyger ut ur sidan och in i en ny vy.

---

### 🔔 Smart Bevakningslista & Sökning (Watchlist)
- **Smarta förslagschips**: Vid skapande av bevakningsord genereras relevanta sökordsförslag.
- **Matchning av flera sökord**: Alla sökord måste matchar rabatten t.ex. *"Arla Mjölk"*).
- **WatchlistHeader**: Anpassningsbar menyrad överst i bevakningsvyn som visar dina aktiva bevakningar som "chips". Raderna visar dynamiskt senaste tillagda bevakningar.
- **Visa alla bevakningar (`WatchlistManagerDetailView`)**: Klicka på *"Visa alla"* för att öppna en helskärmsvy där du kan söka, redigera och ta bort dina bevaka-ord, komplett med en alfabetisk snabbspårningsrad (**A–Ö Index Bar**).

---

### 📱 Design & Användarupplevelse
- **Material 3 & Mörkt läge (Dark Mode)**: Fullt stöd för både ljust och mörkt tema. I dark mode har rabattkorten eleganta gradient-highlights.
- **Persistens & Tillståndshantering**: Sparar nedladdade rabatter, dina valda rabatter, bevakningsord och vald filterflik lokalt via Jetpack DataStore. Skärm bevaras sömlöst vid skärmrotation och tilt.

---

### 🏪 Matvarukedjor
- **Willys** *(Nuvarande implementerad)*
- Arkitekturen är förberedd för att enkelt bygga ut med stöd för fler kedjor.

---

## 🚀 Att göra / Framtida funktioner
- [ ] Möjlighet att lägga till egna varor till inköpslistan.
- [ ] Fler matvarukedjor (ICA, Coop, City Gross m.fl.)
- [ ] AI-genererade receptförslag baserade på bevakade/valda rabatter (Gemini-integration)
- [ ] Möjlighet att donera / stötta utvecklingen

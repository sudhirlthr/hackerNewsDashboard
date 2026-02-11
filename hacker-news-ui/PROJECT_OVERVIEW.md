# Hacker News Modern Reader - Project Overview

## 🎨 What I Built For You

A beautiful, production-ready React application with:

### Visual Design
- **Editorial/Magazine Aesthetic** - Bold, distinctive typography with high contrast
- **Premium Fonts**: 
  - Playfair Display (elegant serif for headlines)
  - IBM Plex Mono (modern monospace for metadata)
  - Crimson Pro (refined serif for body text)
- **Color Scheme**: Classic black/white with orange accents (tribute to HN)
- **Smooth Animations**: Powered by Framer Motion
- **Responsive Design**: Perfect on desktop, tablet, and mobile

### Key Features
✅ Auto-refresh every 30 seconds
✅ Three view modes: Top Stories, Latest, All
✅ Real-time story updates with new story indicators
✅ Click any story to open in new tab
✅ Elegant loading states and error handling
✅ Hover effects and micro-interactions
✅ Fully responsive layout

## 📁 Project Structure

```
hacker-news-ui/
├── package.json              # Dependencies and scripts
├── vite.config.js           # Dev server + proxy configuration
├── index.html               # HTML template with font imports
├── README.md                # Comprehensive documentation
├── QUICKSTART.md            # Quick setup guide
├── .gitignore              # Git ignore rules
├── public/
│   └── hn-icon.svg         # Favicon
└── src/
    ├── main.jsx            # React entry point
    ├── App.jsx             # Main component (all logic here)
    └── App.css             # Complete styling
```

## 🔌 API Integration

The app connects to your Spring Boot backend using these endpoints:

- **Top Stories**: `GET /api/stories/top?limit=20`
- **Latest Stories**: `GET /api/stories/toplatest?limit=20`
- **All Stories**: `GET /api/stories/all`

The Vite proxy automatically forwards all `/api` requests to `http://localhost:8081`.

## 🚀 How to Run (3 Simple Steps)

### 1. Install Node.js
If you don't have Node.js:
- Download from: https://nodejs.org/
- Install the LTS version
- Verify: Open terminal and run `node --version`

### 2. Install Dependencies
Open terminal in the `hacker-news-ui` folder:
```bash
npm install
```

### 3. Start Both Servers
**Terminal 1** - Start your Spring Boot backend:
```bash
# Your usual command to start Spring Boot
# e.g., ./mvnw spring-boot:run or java -jar your-app.jar
```

**Terminal 2** - Start the React frontend:
```bash
cd hacker-news-ui
npm run dev
```

### 4. Open Browser
Navigate to: **http://localhost:3000**

## 📊 What You'll See

1. **Header**: Large editorial-style title with view selector buttons
2. **Stories Grid**: Cards displaying each story with:
   - Author and time posted
   - Story title (clickable)
   - Domain (if available)
   - Points (score) and comment count
3. **Auto-refresh indicator**: Pulsing orange dot showing live updates
4. **Smooth animations**: Stories fade in, new stories slide in

## 🎯 User Experience

- **Click any story** → Opens in new tab
- **Switch views** → Instantly loads different story types
- **Auto-updates** → New stories appear every 30 seconds with animation
- **Hover over cards** → Smooth elevation effect with orange accent bar

## ⚙️ Configuration Options

### Change Backend Port
Edit `vite.config.js`:
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:YOUR_PORT',
    changeOrigin: true
  }
}
```

### Adjust Refresh Interval
Edit `src/App.jsx`:
```javascript
const REFRESH_INTERVAL = 60000 // 60 seconds instead of 30
```

### Change Story Limits
Edit `src/App.jsx`, in the fetchStories function:
```javascript
endpoint = `${API_BASE_URL}/top?limit=50` // Show 50 instead of 20
```

### Customize Colors
Edit `src/App.css`:
```css
:root {
  --color-accent: #your-color; /* Change orange to any color */
}
```

## 🛠️ Tech Stack

- **React 18** - Modern UI library
- **Vite** - Lightning-fast build tool
- **Axios** - HTTP client
- **Framer Motion** - Smooth animations
- **Lucide React** - Beautiful icons

## 📱 Responsive Breakpoints

- Desktop: Full grid layout (2-3 columns)
- Tablet: 2 columns
- Mobile: Single column, optimized touch targets

## 🌟 Design Highlights

1. **Typography Hierarchy**: Large display font for impact, monospace for data
2. **Breathing Room**: Generous white space, not cluttered
3. **Subtle Motion**: Animations enhance, don't distract
4. **Accessibility**: Reduced motion support, keyboard navigation
5. **Performance**: Optimized re-renders, smooth 60fps animations

## 🔥 Pro Tips

1. **Keyboard Shortcuts**: Open stories with Enter key when focused
2. **Middle Click**: Middle-click stories to open in background tab
3. **Performance**: The app only re-fetches when needed, not on every render
4. **New Stories**: Watch for the slide-in animation on new stories

## 📝 Customization Ideas

Want to enhance it further? Consider adding:
- Dark mode toggle
- Search functionality
- Filter by minimum score
- Date range filtering
- Infinite scroll
- Comments preview
- Share buttons
- Save favorites
- Reading list

## 🐛 Troubleshooting

**Stories not loading?**
- Check Spring Boot is running on port 8081
- Open http://localhost:8081/api/stories/top in browser
- Check browser console for errors

**npm install fails?**
- Delete `node_modules` folder
- Delete `package-lock.json`
- Run `npm install` again

**Port 3000 in use?**
- Change port in `vite.config.js`: `server: { port: 3001 }`

## 📚 Documentation Files

- **README.md**: Full documentation with all details
- **QUICKSTART.md**: Quick 5-step setup guide
- **This file**: High-level overview

## 🎉 You're All Set!

Your Hacker News Modern Reader is ready to go. The combination of:
- Your robust Spring Boot backend
- This beautiful React frontend
- Auto-refresh functionality
- Smooth animations

Creates a premium reading experience for Hacker News stories!

---

**Questions?** Check the README.md for detailed troubleshooting and configuration options.

**Enjoy your new Hacker News reader! 🚀**

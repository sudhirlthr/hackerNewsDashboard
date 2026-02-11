# Hacker News Modern Reader

A beautiful, modern React UI for browsing Hacker News stories with auto-refresh functionality.

## ✨ Features

- **Real-time Updates**: Auto-refresh every 30 seconds to fetch new stories
- **Multiple Views**: Switch between Top Stories, Latest, and All stories
- **Elegant Design**: Modern editorial/magazine aesthetic with bold typography
- **Smooth Animations**: Framer Motion for delightful interactions
- **Responsive Layout**: Works beautifully on desktop, tablet, and mobile
- **Performance Optimized**: Fast loading and smooth scrolling

## 🎨 Design Highlights

- **Typography**: Playfair Display (headlines), IBM Plex Mono (metadata), Crimson Pro (body)
- **Color Scheme**: Black & white with orange accents (nod to Hacker News)
- **Layout**: Card-based grid with hover effects and micro-interactions
- **Animations**: Staggered reveals, smooth transitions, and loading states

## 📋 Prerequisites

Before running this application, make sure you have:

1. **Node.js** (v18 or higher)
   - Download from: https://nodejs.org/
   - Verify installation: `node --version`

2. **npm** (comes with Node.js)
   - Verify installation: `npm --version`

3. **Your Spring Boot Backend** running on `http://localhost:8081`
   - Make sure your StoryController is accessible
   - The CORS configuration in your controller allows all origins (already configured)

## 🚀 Installation & Setup

### Step 1: Navigate to the Project Directory

```bash
cd hacker-news-ui
```

### Step 2: Install Dependencies

```bash
npm install
```

This will install:
- React 18
- Vite (fast build tool)
- Axios (HTTP client)
- Framer Motion (animations)
- Lucide React (icons)

### Step 3: Start Your Backend

Make sure your Spring Boot application is running on port 8081. Your backend should expose these endpoints:
- `GET /api/stories/top?limit=20`
- `GET /api/stories/toplatest?limit=20`
- `GET /api/stories/all`

### Step 4: Start the Development Server

```bash
npm run dev
```

The application will start at `http://localhost:3000`

### Step 5: Open in Browser

Navigate to `http://localhost:3000` in your browser.

## 🎯 How It Works

### API Integration

The app uses Vite's proxy configuration to forward `/api` requests to your Spring Boot backend:

```javascript
// vite.config.js
proxy: {
  '/api': {
    target: 'http://localhost:8081',
    changeOrigin: true
  }
}
```

This means when the frontend makes a request to `/api/stories/top`, it's automatically forwarded to `http://localhost:8081/api/stories/top`.

### Auto-Refresh

Stories automatically refresh every 30 seconds. New stories are highlighted with a subtle animation.

### View Switching

- **Top Stories**: Shows the top 20 stories by score
- **Latest**: Shows the latest 20 stories
- **All**: Shows all available stories

## 📱 Usage

1. **Browse Stories**: Click on any story card to open it in a new tab
2. **Switch Views**: Use the buttons at the top to switch between different story feeds
3. **Auto-Refresh**: Stories update automatically - watch for the pulsing indicator
4. **Hover Effects**: Hover over cards to see smooth animations and the orange accent bar

## 🛠️ Project Structure

```
hacker-news-ui/
├── index.html          # HTML template
├── package.json        # Dependencies and scripts
├── vite.config.js      # Vite configuration with proxy
├── src/
│   ├── main.jsx        # React entry point
│   ├── App.jsx         # Main component with logic
│   └── App.css         # Styles and animations
```

## 🔧 Configuration

### Change Backend URL

If your backend is running on a different port, update `vite.config.js`:

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:YOUR_PORT',
    changeOrigin: true
  }
}
```

### Adjust Auto-Refresh Interval

In `App.jsx`, modify the `REFRESH_INTERVAL` constant (in milliseconds):

```javascript
const REFRESH_INTERVAL = 30000 // 30 seconds
```

### Customize Story Limit

Change the `limit` parameter in the API calls within `App.jsx`:

```javascript
endpoint = `${API_BASE_URL}/top?limit=50` // Show 50 stories instead of 20
```

## 🏗️ Build for Production

To create a production build:

```bash
npm run build
```

This generates optimized files in the `dist/` folder.

To preview the production build:

```bash
npm run preview
```

## 🎨 Customization

### Colors

Edit CSS variables in `src/App.css`:

```css
:root {
  --color-primary: #000000;
  --color-accent: #ff6600;  /* Change to your preferred accent color */
}
```

### Fonts

Replace fonts in `index.html` and update CSS variables:

```css
:root {
  --font-display: 'Your Display Font', serif;
  --font-mono: 'Your Mono Font', monospace;
  --font-body: 'Your Body Font', serif;
}
```

## 🐛 Troubleshooting

### Backend Connection Issues

**Problem**: Stories not loading, network errors

**Solution**:
1. Verify your Spring Boot backend is running: `http://localhost:8081/api/stories/top`
2. Check CORS configuration in StoryController
3. Ensure the proxy is configured correctly in `vite.config.js`

### Port Already in Use

**Problem**: Port 3000 is already occupied

**Solution**: 
1. Kill the process using port 3000
2. Or change the port in `vite.config.js`:
   ```javascript
   server: {
     port: 3001
   }
   ```

### npm install Fails

**Problem**: Dependency installation errors

**Solution**:
1. Delete `node_modules` and `package-lock.json`
2. Run `npm install` again
3. If issues persist, try `npm install --legacy-peer-deps`

## 📦 Dependencies

- **React 18**: UI library
- **Vite**: Build tool and dev server
- **Axios**: HTTP client for API requests
- **Framer Motion**: Animation library
- **Lucide React**: Beautiful icon set

## 🌟 Features to Add

Some ideas for enhancements:
- Search functionality
- Story filtering by date range and minimum score
- Dark mode toggle
- Save favorite stories
- Infinite scroll
- Comments preview
- Share functionality

## 📄 License

This project is open source and available for personal and commercial use.

## 🤝 Contributing

Feel free to customize and enhance this UI to match your needs!

---

**Built with ❤️ using React, Vite, and Framer Motion**

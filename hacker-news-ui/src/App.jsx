import { useState, useEffect, useCallback } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { ArrowUp, MessageCircle, Clock, Newspaper, TrendingUp, Sparkles } from 'lucide-react'
import axios from 'axios'
import './App.css'

const API_BASE_URL = '/api/stories'
const REFRESH_INTERVAL = 30000 // 30 seconds

function App() {
  const [stories, setStories] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [currentView, setCurrentView] = useState('top')
  const [previousStoryIds, setPreviousStoryIds] = useState(new Set())

  const fetchStories = useCallback(async () => {
    try {
      setError(null)
      let endpoint = ''
      
      switch (currentView) {
        case 'top':
          endpoint = `${API_BASE_URL}/top?limit=20`
          break
        case 'latest':
          endpoint = `${API_BASE_URL}/toplatest?limit=20`
          break
        case 'all':
          endpoint = `${API_BASE_URL}/all`
          break
        default:
          endpoint = `${API_BASE_URL}/top?limit=20`
      }

      const response = await axios.get(endpoint)
      const newStories = response.data
      
      // Track which stories are new
      const currentIds = new Set(stories.map(s => s.story_id))
      const updatedStories = newStories.map(story => ({
        ...story,
        isNew: !currentIds.has(story.story_id) && currentIds.size > 0
      }))
      
      setStories(updatedStories)
      setPreviousStoryIds(new Set(newStories.map(s => s.story_id)))
      setLoading(false)
    } catch (err) {
      console.error('Error fetching stories:', err)
      setError(err.message || 'Failed to fetch stories')
      setLoading(false)
    }
  }, [currentView, stories])

  // Initial fetch
  useEffect(() => {
    fetchStories()
  }, [currentView])

  // Auto-refresh
  useEffect(() => {
    const interval = setInterval(() => {
      fetchStories()
    }, REFRESH_INTERVAL)

    return () => clearInterval(interval)
  }, [fetchStories])

  const formatTime = (date) => {
    const now = new Date()
    const storyDate = new Date(date)
    const diffMs = now - storyDate
    const diffMins = Math.floor(diffMs / 60000)
    const diffHours = Math.floor(diffMins / 60)
    const diffDays = Math.floor(diffHours / 24)

    if (diffMins < 1) return 'just now'
    if (diffMins < 60) return `${diffMins}m ago`
    if (diffHours < 24) return `${diffHours}h ago`
    return `${diffDays}d ago`
  }

  const extractDomain = (url) => {
    if (!url) return 'news.ycombinator.com'
    try {
      const domain = new URL(url).hostname
      return domain.replace('www.', '')
    } catch {
      return url
    }
  }

  const openStory = (story) => {
    if (story.url) {
      window.open(story.url, '_blank', 'noopener,noreferrer')
    } else {
      window.open(`https://news.ycombinator.com/item?id=${story.story_id}`, '_blank', 'noopener,noreferrer')
    }
  }

  return (
    <div className="app">
      <header className="header">
        <div className="header-content">
          <div className="header-title">
            <h1 className="logo">
              <span className="logo-accent">H</span>ACKER NEWS
            </h1>
            <p className="tagline">Modern Reader</p>
          </div>
          
          <div className="controls">
            <div className="view-selector">
              <button
                className={`view-btn ${currentView === 'top' ? 'active' : ''}`}
                onClick={() => setCurrentView('top')}
              >
                <TrendingUp size={14} style={{ display: 'inline', marginRight: '6px' }} />
                Top Stories
              </button>
              <button
                className={`view-btn ${currentView === 'latest' ? 'active' : ''}`}
                onClick={() => setCurrentView('latest')}
              >
                <Sparkles size={14} style={{ display: 'inline', marginRight: '6px' }} />
                Latest
              </button>
              <button
                className={`view-btn ${currentView === 'all' ? 'active' : ''}`}
                onClick={() => setCurrentView('all')}
              >
                <Newspaper size={14} style={{ display: 'inline', marginRight: '6px' }} />
                All
              </button>
            </div>
            
            <div className="refresh-info">
              <span className="refresh-dot"></span>
              Auto-refresh every 30s
            </div>
          </div>
        </div>
      </header>

      <main>
        {loading && stories.length === 0 ? (
          <div className="loading-container">
            <div className="loading-spinner"></div>
            <p className="loading-text">Loading Stories...</p>
          </div>
        ) : error ? (
          <div className="error-container">
            <h2 className="error-title">Unable to Load Stories</h2>
            <p className="error-message">{error}</p>
          </div>
        ) : stories.length === 0 ? (
          <div className="empty-state">
            <Newspaper className="empty-icon" />
            <h2 className="empty-title">No Stories Found</h2>
            <p className="empty-text">Check back soon for updates</p>
          </div>
        ) : (
          <AnimatePresence mode="wait">
            <motion.div
              key={currentView}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -20 }}
              transition={{ duration: 0.3 }}
              className="stories-grid"
            >
              {stories.map((story, index) => (
                <motion.div
                  key={story.story_id}
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: index * 0.05, duration: 0.3 }}
                  className={`story-card ${story.isNew ? 'new-story' : ''}`}
                  onClick={() => openStory(story)}
                >
                  <div className="story-meta">
                    <span>{story.author || 'Unknown'}</span>
                    <span>•</span>
                    <span>{formatTime(story.time)}</span>
                  </div>
                  
                  <h2 className="story-title">{story.title}</h2>
                  
                  {story.url && (
                    <div className="story-url">{extractDomain(story.url)}</div>
                  )}
                  
                  <div className="story-stats">
                    <div className="stat">
                      <ArrowUp className="stat-icon" />
                      <span className="stat-value">{story.score || 0}</span>
                      <span className="stat-label">points</span>
                    </div>
                    
                    {story.descendants != null && (
                      <div className="stat">
                        <MessageCircle className="stat-icon" />
                        <span className="stat-value">{story.descendants}</span>
                        <span className="stat-label">comments</span>
                      </div>
                    )}
                  </div>
                </motion.div>
              ))}
            </motion.div>
          </AnimatePresence>
        )}
      </main>
    </div>
  )
}

export default App

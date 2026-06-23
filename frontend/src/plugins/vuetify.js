import { createVuetify } from 'vuetify'

const storedTheme = localStorage.getItem('bmp-theme') || 'light'

export default createVuetify({
  theme: {
    defaultTheme: storedTheme,
    themes: {
      light: {
        dark: false,
        colors: {
          primary: '#6c63ff',
          secondary: '#00bfa5',
          background: '#f6f7fb',
          surface: '#ffffff',
        },
      },
      dark: {
        dark: true,
        colors: {
          primary: '#8f88ff',
          secondary: '#4dd0e1',
          background: '#121212',
          surface: '#1e1e1e',
        },
      },
    },
  },
})

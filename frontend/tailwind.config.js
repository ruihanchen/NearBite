/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      boxShadow: {
        card: '0 4px 20px -2px rgba(41, 37, 36, 0.07)',
        'card-hover': '0 8px 30px -4px rgba(41, 37, 36, 0.12)',
      },
    },
  },
  plugins: [],
}
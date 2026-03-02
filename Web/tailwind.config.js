/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        background: '#0B1121',  //En arka plan lacivert/siyah
        card: '#151C2C',        //İçerideki form kartının rengi
        primary: '#7C6AED',     //Font moru
        primaryHover: '#6D28D9'
      }
    },
  },
  plugins: [],
}


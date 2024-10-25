import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { Toaster } from 'react-hot-toast'
import { AuthProvider } from './context/AuthContext'
import { CartProvider } from './context/CartContext'
import ErrorBoundary from './components/ErrorBoundary'
import ProtectedRoute from './components/ProtectedRoute'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import FloatingCartButton from './components/FloatingCartButton'
import Home from './pages/Home'
import Login from './pages/Login'
import RestaurantDetail from './pages/RestaurantDetail'
import Cart from './pages/Cart'
import OrderHistory from './pages/OrderHistory'
import OwnerDashboard from './pages/OwnerDashboard'
import Favorites from './pages/Favorites'
import NotFound from './pages/NotFound'
 
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60 * 1000,
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
})
 
function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          <CartProvider>
            <ErrorBoundary>
              <div className="min-h-screen flex flex-col bg-stone-50">
                <Navbar />
                <Routes>
                  <Route path="/" element={<Home />} />
                  <Route path="/login" element={<Login />} />
                  <Route path="/restaurant/:id" element={<RestaurantDetail />} />
                  <Route path="/cart" element={
                    <ProtectedRoute><Cart /></ProtectedRoute>
                  } />
                  <Route path="/orders" element={
                    <ProtectedRoute><OrderHistory /></ProtectedRoute>
                  } />
                  <Route path="/dashboard" element={
                    <ProtectedRoute role="OWNER"><OwnerDashboard /></ProtectedRoute>
                  } />
                  <Route path="/favorites" element={
                    <ProtectedRoute><Favorites /></ProtectedRoute>
                  } />
                  <Route path="*" element={<NotFound />} />
                </Routes>
                <Footer />
                <FloatingCartButton />
              </div>
              <Toaster position="top-right" />
            </ErrorBoundary>
          </CartProvider>
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  )
}
 
export default App
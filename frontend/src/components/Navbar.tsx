import { useState, useEffect } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'

export default function Navbar() {
    const { user, logout } = useAuth()
    const { cartCount } = useCart()
    const navigate = useNavigate()
    const { pathname } = useLocation()
    const [menuOpen, setMenuOpen] = useState(false)

    // close mobile menu on navigation
    useEffect(() => {
        setMenuOpen(false)
    }, [pathname])

    const handleLogout = () => {
        logout()
        navigate('/')
    }

    const linkClass = (path: string) =>
        `pb-0.5 border-b-2 transition-colors ${
            pathname === path
                ? 'text-orange-600 border-orange-600'
                : 'text-stone-700 border-transparent hover:text-orange-600'
        }`

    const mobileLinkClass = (path: string) =>
        `block py-2 transition-colors ${
            pathname === path ? 'text-orange-600 font-semibold' : 'text-stone-700'
        }`

    const navLinks = (
        <>
            {user?.role === 'OWNER' && (
                <Link to="/dashboard" className={linkClass('/dashboard')}>Dashboard</Link>
            )}
            <Link to="/favorites" className={linkClass('/favorites')}>Favorites</Link>
            <Link to="/orders" className={linkClass('/orders')}>My Orders</Link>
            <Link to="/cart" className={linkClass('/cart')}>
                Cart
                {cartCount > 0 && (
                    <span className="ml-1 px-1.5 py-0.5 bg-orange-600 text-white text-xs rounded-full">
            {cartCount}
          </span>
                )}
            </Link>
            <span className="text-sm text-stone-500">Hi, {user?.email.split('@')[0]}</span>
            <button
                onClick={handleLogout}
                className="px-3 py-1.5 border border-stone-300 rounded text-stone-500 text-sm transition-colors hover:border-orange-600 hover:text-orange-600"
            >
                Logout
            </button>
        </>
    )

    const mobileNavLinks = (
        <>
            {user?.role === 'OWNER' && (
                <Link to="/dashboard" className={mobileLinkClass('/dashboard')}>Dashboard</Link>
            )}
            <Link to="/favorites" className={mobileLinkClass('/favorites')}>Favorites</Link>
            <Link to="/orders" className={mobileLinkClass('/orders')}>My Orders</Link>
            <Link to="/cart" className={mobileLinkClass('/cart')}>
                Cart
                {cartCount > 0 && (
                    <span className="ml-2 px-1.5 py-0.5 bg-orange-600 text-white text-xs rounded-full">
            {cartCount}
          </span>
                )}
            </Link>
            <div className="border-t border-stone-200 pt-2 mt-1">
                <span className="block text-sm text-stone-500 mb-2">Hi, {user?.email.split('@')[0]}</span>
                <button
                    onClick={handleLogout}
                    className="px-3 py-1.5 border border-stone-300 rounded text-stone-500 text-sm transition-colors hover:border-orange-600 hover:text-orange-600"
                >
                    Logout
                </button>
            </div>
        </>
    )

    return (
        <nav className="bg-white border-b border-stone-200 sticky top-0 z-50">
            <div className="flex justify-between items-center px-6 py-3">
                <Link to="/" className="text-2xl font-bold text-orange-600 no-underline">NearBite</Link>

                {user ? (
                    <>
                        {/* desktop */}
                        <div className="hidden md:flex items-center gap-4">
                            {navLinks}
                        </div>

                        {/* mobile hamburger */}
                        <button
                            onClick={() => setMenuOpen(!menuOpen)}
                            aria-label={menuOpen ? 'Close menu' : 'Open menu'}
                            className="md:hidden bg-transparent border-none text-stone-700 text-xl cursor-pointer p-1"
                        >
                            {menuOpen ? '✕' : '☰'}
                        </button>
                    </>
                ) : (
                    <Link to="/login" className={linkClass('/login')}>Login</Link>
                )}
            </div>

            {/* mobile dropdown */}
            {menuOpen && user && (
                <div className="md:hidden border-t border-stone-200 px-6 py-3 flex flex-col">
                    {mobileNavLinks}
                </div>
            )}
        </nav>
    )
}
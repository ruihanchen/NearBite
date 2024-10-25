import { Link } from 'react-router-dom'
 
export default function NotFound() {
  return (
    <div className="text-center py-16 px-8">
      <h1 className="text-6xl font-bold text-stone-300 mb-2">404</h1>
      <p className="text-stone-400 mb-6">This page doesn't exist</p>
      <Link to="/" className="text-orange-600 font-semibold no-underline hover:underline">
        Back to Home
      </Link>
    </div>
  )
}
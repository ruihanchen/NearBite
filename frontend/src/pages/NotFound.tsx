import { Link } from 'react-router-dom'
 
export default function NotFound() {
  return (
    <div style={{ textAlign: 'center', padding: '4rem 2rem' }}>
      <h1 style={{ fontSize: '3rem', marginBottom: '0.5rem' }}>404</h1>
      <p style={{ color: 'var(--color-text-muted)', marginBottom: '1.5rem' }}>
        This page doesn't exist
      </p>
      <Link
        to="/"
        style={{
          color: 'var(--color-primary)',
          fontWeight: 600,
          textDecoration: 'none',
        }}
      >
        Back to Home
      </Link>
    </div>
  )
}
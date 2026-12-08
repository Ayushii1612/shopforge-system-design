import { useEffect, useMemo, useState } from 'react'
import { Search, ShoppingBag, User, Minus, Plus, X, ArrowRight, Check } from 'lucide-react'
import './App.css'

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

type Variant = {
  sku: string
  name: string
  price: number
  currency: string
  stockCount: number
}

type Product = {
  id: string
  name: string
  categoryId: string
  variants: Variant[]
}

type CartItem = {
  sku: string
  quantity: number
  unitPrice: number
  currency: string
  lineTotal: number
}

const productImages = [
  'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=85',
  'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=85',
  'https://images.unsplash.com/photo-1503602642458-232111445657?auto=format&fit=crop&w=900&q=85',
  'https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?auto=format&fit=crop&w=900&q=85',
]

function App() {
  const [products, setProducts] = useState<Product[]>([])
  const [cart, setCart] = useState<CartItem[]>([])
  const [query, setQuery] = useState('')
  const [cartOpen, setCartOpen] = useState(false)
  const [loginOpen, setLoginOpen] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [session, setSession] = useState(() => {
    const value = localStorage.getItem('shopforge-session')
    return value ? JSON.parse(value) as { accessToken: string; email: string; userId: string } : null
  })
  const [notice, setNotice] = useState('')

  useEffect(() => {
    fetch(`${API_URL}/api/v1/catalog/products?size=20`)
      .then((response) => {
        if (!response.ok) throw new Error('Catalog unavailable')
        return response.json()
      })
      .then(setProducts)
      .catch(() => setProducts([]))
  }, [])

  const filtered = useMemo(() => {
    const needle = query.trim().toLowerCase()
    if (!needle) return products
    return products.filter((product) =>
      product.name.toLowerCase().includes(needle)
      || product.variants.some((variant) => variant.sku.toLowerCase().includes(needle)),
    )
  }, [products, query])

  const subtotal = cart.reduce((total, item) => total + item.lineTotal, 0)

  async function login() {
    const response = await fetch(`${API_URL}/api/v1/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    })
    if (!response.ok) {
      setNotice('Login failed')
      return
    }
    const result = await response.json()
    const next = { accessToken: result.accessToken, email: result.email, userId: result.userId }
    localStorage.setItem('shopforge-session', JSON.stringify(next))
    setSession(next)
    setLoginOpen(false)
    setNotice('Signed in')
  }

  function addToCart(product: Product) {
    const variant = product.variants[0]
    if (!variant) return
    setCart((current) => {
      const existing = current.find((item) => item.sku === variant.sku)
      if (existing) {
        return current.map((item) => item.sku === variant.sku
          ? { ...item, quantity: item.quantity + 1, lineTotal: item.unitPrice * (item.quantity + 1) }
          : item)
      }
      return [...current, {
        sku: variant.sku,
        quantity: 1,
        unitPrice: variant.price,
        currency: variant.currency,
        lineTotal: variant.price,
      }]
    })
    setNotice(`${product.name} added`)
  }

  function changeQuantity(sku: string, delta: number) {
    setCart((current) => current
      .map((item) => item.sku === sku
        ? { ...item, quantity: item.quantity + delta, lineTotal: item.unitPrice * (item.quantity + delta) }
        : item)
      .filter((item) => item.quantity > 0))
  }

  async function checkout() {
    if (!session) {
      setLoginOpen(true)
      return
    }
    const idempotencyKey = crypto.randomUUID()
    const response = await fetch(`${API_URL}/api/v1/checkout`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${session.accessToken}`,
        'X-User-Id': session.userId,
        'Idempotency-Key': idempotencyKey,
      },
      body: JSON.stringify({
        address: '123 Market Street',
        shippingMethod: 'STANDARD',
        couponCode: null,
      }),
    })
    if (!response.ok) {
      setNotice('Checkout could not be completed')
      return
    }
    setCart([])
    setCartOpen(false)
    setNotice('Order confirmed')
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <button className="brand" aria-label="ShopForge home" onClick={() => setQuery('')}>
          <span className="brand-mark"><ShoppingBag size={20} /></span>
          <span>ShopForge</span>
        </button>
        <nav className="nav-links" aria-label="Primary navigation">
          <button className="nav-active" onClick={() => setQuery('')}>Shop</button>
          <button onClick={() => setQuery('')}>New arrivals</button>
        </nav>
        <div className="header-actions">
          <button className="icon-button" aria-label="Account" onClick={() => setLoginOpen(true)}>
            <User size={20} />
          </button>
          <button className="cart-button" onClick={() => setCartOpen(true)}>
            <ShoppingBag size={19} />
            <span>Cart</span>
            <strong>{cart.reduce((count, item) => count + item.quantity, 0)}</strong>
          </button>
        </div>
      </header>

      <main>
        <section className="catalog-heading">
          <div>
            <p className="eyebrow">Curated essentials</p>
            <h1>Find your everyday upgrade.</h1>
          </div>
          <label className="search-box">
            <Search size={18} />
            <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search products" />
          </label>
        </section>

        <section className="product-grid" aria-live="polite">
          {filtered.map((product, index) => {
            const variant = product.variants[0]
            return (
              <article className="product-card" key={product.id}>
                <div className="product-image">
                  <img src={productImages[index % productImages.length]} alt={product.name} />
                  {variant?.stockCount === 0 && <span className="stock-label">Out of stock</span>}
                </div>
                <div className="product-meta">
                  <div>
                    <p>{product.name}</p>
                    {variant && <strong>${variant.price.toFixed(2)}</strong>}
                  </div>
                  <button
                    className="add-button"
                    onClick={() => addToCart(product)}
                    disabled={!variant || variant.stockCount === 0}
                    aria-label={`Add ${product.name} to cart`}
                  >
                    <Plus size={18} />
                  </button>
                </div>
              </article>
            )
          })}
          {filtered.length === 0 && (
            <div className="empty-state">No products match “{query}”.</div>
          )}
        </section>
      </main>

      {notice && (
        <button className="notice" onClick={() => setNotice('')} aria-label="Dismiss notification">
          <Check size={16} /> {notice}
        </button>
      )}

      {cartOpen && (
        <div className="overlay" role="presentation" onMouseDown={(event) => {
          if (event.target === event.currentTarget) setCartOpen(false)
        }}>
          <aside className="cart-drawer" aria-label="Shopping cart">
            <div className="drawer-header">
              <h2>Your cart</h2>
              <button className="icon-button" onClick={() => setCartOpen(false)} aria-label="Close cart"><X size={20} /></button>
            </div>
            <div className="cart-items">
              {cart.map((item) => (
                <div className="cart-item" key={item.sku}>
                  <div className="cart-thumb"><ShoppingBag size={20} /></div>
                  <div className="cart-item-info">
                    <strong>{item.sku}</strong>
                    <span>${item.unitPrice.toFixed(2)}</span>
                  </div>
                  <div className="quantity-control">
                    <button onClick={() => changeQuantity(item.sku, -1)} aria-label="Decrease quantity"><Minus size={14} /></button>
                    <span>{item.quantity}</span>
                    <button onClick={() => changeQuantity(item.sku, 1)} aria-label="Increase quantity"><Plus size={14} /></button>
                  </div>
                </div>
              ))}
              {cart.length === 0 && <p className="cart-empty">Your cart is ready for something good.</p>}
            </div>
            <div className="drawer-footer">
              <div className="subtotal"><span>Subtotal</span><strong>${subtotal.toFixed(2)}</strong></div>
              <button className="checkout-button" onClick={checkout} disabled={cart.length === 0}>
                Checkout <ArrowRight size={18} />
              </button>
            </div>
          </aside>
        </div>
      )}

      {loginOpen && (
        <div className="overlay modal-overlay" role="presentation" onMouseDown={(event) => {
          if (event.target === event.currentTarget) setLoginOpen(false)
        }}>
          <section className="login-modal" aria-label="Sign in">
            <div className="drawer-header">
              <h2>Welcome back</h2>
              <button className="icon-button" onClick={() => setLoginOpen(false)} aria-label="Close"><X size={20} /></button>
            </div>
            <label>Email<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} /></label>
            <label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} /></label>
            <button className="checkout-button" onClick={login}>Sign in <ArrowRight size={18} /></button>
          </section>
        </div>
      )}
    </div>
  )
}

export default App

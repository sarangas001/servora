import { useEffect } from 'react'
import { Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { GuestOnly, RequireAuth } from './auth/guards'
import { ToastProvider } from './components/Toast'
import AppLayout from './layouts/AppLayout'
import AuthLayout from './layouts/AuthLayout'
import PublicLayout from './layouts/PublicLayout'
import Book from './pages/Book'
import BusinessPage from './pages/BusinessPage'
import Explore from './pages/Explore'
import Landing from './pages/Landing'
import NotFound from './pages/NotFound'
import MyBookings from './pages/account/MyBookings'
import Profile from './pages/account/Profile'
import Settings from './pages/account/Settings'
import Categories from './pages/admin/Categories'
import Services from './pages/admin/Services'
import ForgotPassword from './pages/auth/ForgotPassword'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import BusinessManage from './pages/studio/BusinessManage'
import Businesses from './pages/studio/Businesses'
import Overview from './pages/studio/Overview'

/** Scroll to the top on navigation, or to the #hash target when there is one. */
function ScrollManager() {
  const { pathname, hash } = useLocation()
  useEffect(() => {
    if (hash) {
      const t = window.setTimeout(() => document.getElementById(hash.slice(1))?.scrollIntoView({ behavior: 'smooth' }), 80)
      return () => window.clearTimeout(t)
    }
    window.scrollTo({ top: 0 })
  }, [pathname, hash])
  return null
}

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <ScrollManager />
        <Routes>
          <Route element={<PublicLayout />}>
            <Route index element={<Landing />} />
            <Route path="explore" element={<Explore />} />
            <Route path="business/:id" element={<BusinessPage />} />
            <Route
              path="book/:businessId"
              element={
                <RequireAuth roles={['CUSTOMER']}>
                  <Book />
                </RequireAuth>
              }
            />
            <Route path="*" element={<NotFound />} />
          </Route>

          <Route
            element={
              <GuestOnly>
                <AuthLayout />
              </GuestOnly>
            }
          >
            <Route path="login" element={<Login />} />
            <Route path="register" element={<Register />} />
            <Route path="forgot-password" element={<ForgotPassword />} />
          </Route>

          <Route
            element={
              <RequireAuth>
                <AppLayout />
              </RequireAuth>
            }
          >
            <Route
              path="account/bookings"
              element={
                <RequireAuth roles={['CUSTOMER']}>
                  <MyBookings />
                </RequireAuth>
              }
            />
            <Route path="account/profile" element={<Profile />} />
            <Route path="account/settings" element={<Settings />} />
            <Route path="studio" element={<RequireAuth roles={['BUSINESS']} />}>
              <Route index element={<Overview />} />
              <Route path="businesses" element={<Businesses />} />
              <Route path="businesses/:id" element={<BusinessManage />} />
            </Route>
            <Route path="admin" element={<RequireAuth roles={['ADMIN']} />}>
              <Route index element={<Navigate to="services" replace />} />
              <Route path="services" element={<Services />} />
              <Route path="categories" element={<Categories />} />
            </Route>
          </Route>
        </Routes>
      </AuthProvider>
    </ToastProvider>
  )
}

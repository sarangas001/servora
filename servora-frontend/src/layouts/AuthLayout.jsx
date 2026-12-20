import { Outlet } from 'react-router-dom'
import { motion } from 'motion/react'
import { Logo } from '../components/ui'
import Ticket from '../components/Ticket'

const DEMO_DATE = new Date(Date.now() + 86400000 * 3).toISOString().slice(0, 10)

export default function AuthLayout() {
  return (
    <div className="auth">
      <div className="auth__form">
        <div className="auth__top">
          <Logo />
        </div>
        <div className="auth__body">
          <Outlet />
        </div>
        <p className="auth__foot muted">Your details stay between you and the businesses you book with.</p>
      </div>

      <aside className="auth__art" aria-hidden>
        <div className="auth__glow" />
        <motion.p
          className="auth__quote"
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 1, ease: [0.16, 1, 0.3, 1], delay: 0.2 }}
        >
          The appointment, <em>handled.</em>
        </motion.p>
        <motion.div
          className="auth__ticket"
          initial={{ opacity: 0, y: 60, rotate: -8 }}
          animate={{ opacity: 1, y: 0, rotate: -4 }}
          transition={{ duration: 1.2, ease: [0.16, 1, 0.3, 1], delay: 0.35 }}
        >
          <Ticket
            demo
            booking={{
              reference: 'BK 7F3A2',
              businessName: 'Lumen Studio',
              branchName: 'Colombo 07',
              date: DEMO_DATE,
              startTime: '10:30:00',
              endTime: '11:45:00',
              bookingItems: [
                { id: 1, serviceName: 'Signature cut', price: 3500 },
                { id: 2, serviceName: 'Scalp ritual', price: 2200 },
              ],
            }}
          />
        </motion.div>
      </aside>
    </div>
  )
}

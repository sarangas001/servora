import { motion } from 'motion/react'
import { Button } from '../components/ui'
import Ticket from '../components/Ticket'

export default function NotFound() {
  return (
    <div className="container notfound">
      <div>
        <p className="label">Error 404</p>
        <h1 className="display notfound__title">
          No-show<span className="accent">.</span>
        </h1>
        <p className="lead">This page didn’t turn up for its appointment. It may have moved, or the link is off by a letter.</p>
        <div className="hero__ctas">
          <Button to="/" variant="accent" arrow>
            Back to the front desk
          </Button>
          <Button to="/explore" variant="ghost">
            Explore businesses
          </Button>
        </div>
      </div>
      <motion.div
        className="notfound__ticket"
        initial={{ rotate: 0, y: -30, opacity: 0 }}
        animate={{ rotate: 9, y: 0, opacity: 1 }}
        transition={{ type: 'spring', stiffness: 120, damping: 12, delay: 0.2 }}
        aria-hidden
      >
        <Ticket
          compact
          status={{ label: 'Missed', tone: 'danger' }}
          booking={{ reference: 'BK 00404', businessName: 'Page not found', branchName: 'Somewhere on the internet', date: null, startTime: null }}
        />
      </motion.div>
    </div>
  )
}

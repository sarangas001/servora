export const ease = [0.16, 1, 0.3, 1]

/** Parent/child variants for staggered list reveals. */
export const stagger = {
  container: { hidden: {}, show: { transition: { staggerChildren: 0.06 } } },
  item: { hidden: { opacity: 0, y: 18 }, show: { opacity: 1, y: 0, transition: { duration: 0.6, ease } } },
}

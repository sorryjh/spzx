import { ref } from 'vue'

export function useGlassAnimation() {
  const pressing = ref(false)

  function glassPress(el: HTMLElement) {
    pressing.value = true
    el.style.transition = 'transform 200ms cubic-bezier(0.175, 0.885, 0.32, 1.275)'
    el.style.transform = 'scale(0.95)'
    const onEnd = () => {
      pressing.value = false
      el.style.transform = 'scale(1)'
      el.removeEventListener('pointerup', onEnd)
      el.removeEventListener('pointerleave', onEnd)
    }
    el.addEventListener('pointerup', onEnd)
    el.addEventListener('pointerleave', onEnd)
  }

  function glassBounce(el: HTMLElement) {
    el.style.animation = 'none'
    void el.offsetWidth
    el.style.animation = 'scaleIn 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both'
    el.addEventListener('animationend', () => {
      el.style.animation = ''
    }, { once: true })
  }

  function glassSlideUp(el: HTMLElement) {
    el.style.animation = 'none'
    void el.offsetWidth
    el.style.animation = 'fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both'
    el.addEventListener('animationend', () => {
      el.style.animation = ''
    }, { once: true })
  }

  return { pressing, glassPress, glassBounce, glassSlideUp }
}

import { cn } from '@/lib/utils'

interface ToggleSwitchProps {
  checked: boolean
  onChange: () => void
  className?: string
  'aria-label'?: string
}

// 디자인 리뉴얼(Figma OOW) 토글: 켜짐 pont-01, 꺼짐 stroke-01
export function ToggleSwitch({
  checked,
  onChange,
  className,
  'aria-label': ariaLabel,
}: ToggleSwitchProps) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={ariaLabel}
      onClick={onChange}
      className={cn(
        'relative inline-flex h-6 w-11 shrink-0 rounded-full border-2 border-transparent transition-colors duration-200',
        checked ? 'bg-pont-01' : 'bg-stroke-01',
        className,
      )}
    >
      <span
        aria-hidden="true"
        className={cn(
          'pointer-events-none inline-block h-5 w-5 transform rounded-full bg-white shadow transition duration-200 ease-in-out',
          checked ? 'translate-x-5' : 'translate-x-0',
        )}
      />
    </button>
  )
}

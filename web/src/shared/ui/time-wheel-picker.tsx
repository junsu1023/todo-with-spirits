import { type KeyboardEvent, useLayoutEffect, useRef } from 'react'
import { cn } from '@/lib/utils'

const ITEM_HEIGHT = 40

const HOURS = Array.from({ length: 24 }, (_, i) => String(i).padStart(2, '0'))
const MINUTES = Array.from({ length: 60 }, (_, i) => String(i).padStart(2, '0'))

interface WheelColumnProps {
  values: string[]
  value: string
  onChange: (value: string) => void
  label: string
}

// 스크롤하면 가운데 칸에 멈추는 세로 휠. 가운데 칸 값이 선택값이다
function WheelColumn({ values, value, onChange, label }: WheelColumnProps) {
  const ref = useRef<HTMLDivElement>(null)
  const timerRef = useRef<number | undefined>(undefined)
  const index = Math.max(0, values.indexOf(value))

  // 값이 바뀌면(처음 열 때 포함) 그 값이 가운데 오도록 스크롤
  useLayoutEffect(() => {
    const el = ref.current
    if (!el) return
    const target = index * ITEM_HEIGHT
    if (Math.abs(el.scrollTop - target) > 1) el.scrollTop = target
  }, [index])

  // 스크롤이 멈추면 가운데 칸 값으로 바꾼다
  const handleScroll = () => {
    window.clearTimeout(timerRef.current)
    timerRef.current = window.setTimeout(() => {
      const el = ref.current
      if (!el) return
      const next = Math.min(
        values.length - 1,
        Math.max(0, Math.round(el.scrollTop / ITEM_HEIGHT)),
      )
      if (values[next] !== value) onChange(values[next])
    }, 100)
  }

  const scrollToIndex = (i: number) =>
    ref.current?.scrollTo({ top: i * ITEM_HEIGHT, behavior: 'smooth' })

  const handleKeyDown = (e: KeyboardEvent) => {
    if (e.key === 'ArrowUp' && index > 0) {
      e.preventDefault()
      onChange(values[index - 1])
    }
    if (e.key === 'ArrowDown' && index < values.length - 1) {
      e.preventDefault()
      onChange(values[index + 1])
    }
  }

  return (
    <div
      ref={ref}
      role="listbox"
      aria-label={label}
      aria-activedescendant={`${label}-${value}`}
      tabIndex={0}
      onScroll={handleScroll}
      onKeyDown={handleKeyDown}
      className="relative h-[120px] w-16 snap-y snap-mandatory overflow-y-scroll rounded-md outline-none [scrollbar-width:none] focus-visible:ring-1 focus-visible:ring-pont-02 [&::-webkit-scrollbar]:hidden"
    >
      <div style={{ height: ITEM_HEIGHT }} />
      {values.map((v, i) => (
        // biome-ignore lint/a11y/useKeyWithClickEvents: 키보드(위·아래 화살표)는 부모 listbox에서 처리
        <div
          key={v}
          id={`${label}-${v}`}
          role="option"
          aria-selected={v === value}
          tabIndex={-1}
          onClick={() => scrollToIndex(i)}
          className={cn(
            'flex h-10 cursor-pointer snap-center items-center justify-center text-2xl tabular-nums transition-colors',
            v === value ? 'text-pont-01' : 'text-pont-02',
          )}
        >
          {v}
        </div>
      ))}
      <div style={{ height: ITEM_HEIGHT }} />
    </div>
  )
}

interface TimeWheelPickerProps {
  // HH:MM (비어 있으면 00:00으로 보여준다)
  value: string
  onChange: (value: string) => void
  className?: string
}

// 디자인 리뉴얼(Figma OOW 일정 추가) 시간 선택 휠. 기본 <input type="time"> 대신 쓴다
export function TimeWheelPicker({
  value,
  onChange,
  className,
}: TimeWheelPickerProps) {
  const [hour = '00', minute = '00'] = value ? value.split(':') : []

  return (
    <div className={cn('relative flex items-center justify-center', className)}>
      {/* 가운데 선택 줄 */}
      <div className="pointer-events-none absolute inset-x-0 top-1/2 h-10 -translate-y-1/2 rounded-full bg-back-02" />
      <WheelColumn
        values={HOURS}
        value={hour}
        onChange={(h) => onChange(`${h}:${minute}`)}
        label="시"
      />
      <span className="relative px-1 text-2xl text-pont-01">:</span>
      <WheelColumn
        values={MINUTES}
        value={minute}
        onChange={(m) => onChange(`${hour}:${m}`)}
        label="분"
      />
    </div>
  )
}

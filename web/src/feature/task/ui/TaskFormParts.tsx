import type { LucideIcon } from 'lucide-react'
import type { ReactNode } from 'react'
import { cn } from '@/lib/utils'
import type { DayOfWeek } from '../model/type'

// 디자인 리뉴얼(Figma OOW 일정 추가) 할 일·루틴 폼 공통 부품

const WEEKDAYS_KO = ['일', '월', '화', '수', '목', '금', '토']

// 2026-06-01 → 2026. 06. 01 (월)
export function formatDateLabel(date: string) {
  const d = new Date(`${date}T00:00:00`)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}. ${m}. ${day} (${WEEKDAYS_KO[d.getDay()]})`
}

// 09:30 → 09 : 30
export function formatTimeLabel(time: string) {
  const [h = '00', m = '00'] = time.split(':')
  return `${h} : ${m}`
}

// 아이콘 + 라벨 + 오른쪽 값으로 된 한 줄
export function FormRow({
  icon: Icon,
  label,
  children,
  last = false,
}: {
  icon: LucideIcon
  label: string
  children?: ReactNode
  last?: boolean
}) {
  return (
    <div
      className={cn(
        'flex items-center justify-between gap-3 py-3',
        !last && 'border-b border-stroke-01',
      )}
    >
      <span className="flex items-center gap-2 text-sm text-pont-02">
        <Icon size={18} strokeWidth={1.5} />
        {label}
      </span>
      {children}
    </div>
  )
}

// 행 묶음 카드 (흰 배경 + stroke-01 테두리)
// ring(바깥 그림자)은 스크롤 영역 끝에서 잘려서 안쪽에 그려지는 border를 쓴다
export function FormCard({
  children,
  className,
}: {
  children: ReactNode
  className?: string
}) {
  return (
    <div
      className={cn(
        'flex flex-col rounded-md border border-stroke-01 bg-white px-3',
        className,
      )}
    >
      {children}
    </div>
  )
}

// 중요·공휴일 제외 체크박스 (Figma: 분홍 사각 체크)
export function Checkbox({
  checked,
  onChange,
  'aria-label': ariaLabel,
}: {
  checked: boolean
  onChange: () => void
  'aria-label'?: string
}) {
  return (
    <button
      type="button"
      aria-pressed={checked}
      aria-label={ariaLabel}
      onClick={onChange}
      className={cn(
        'flex size-5 shrink-0 items-center justify-center rounded-sm transition-colors',
        checked ? 'bg-key-02-b' : 'border border-pont-grey bg-white',
      )}
    >
      {checked && (
        <svg
          viewBox="0 0 10 8"
          fill="none"
          className="h-3 w-3"
          aria-hidden="true"
        >
          <path
            d="M1 4L3.5 6.5L9 1"
            stroke="white"
            strokeWidth="1.5"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      )}
    </button>
  )
}

const DAY_OPTIONS: { label: string; value: DayOfWeek }[] = [
  { label: '일', value: 'SUNDAY' },
  { label: '월', value: 'MONDAY' },
  { label: '화', value: 'TUESDAY' },
  { label: '수', value: 'WEDNESDAY' },
  { label: '목', value: 'THURSDAY' },
  { label: '금', value: 'FRIDAY' },
  { label: '토', value: 'SATURDAY' },
]

// 매주 반복 요일 선택 (Figma: 네모 칸, 선택 시 pont-01 테두리)
export function WeekdayPicker({
  value,
  onToggle,
}: {
  value: DayOfWeek[]
  onToggle: (day: DayOfWeek) => void
}) {
  return (
    <div className="flex gap-1.5">
      {DAY_OPTIONS.map((day) => {
        const selected = value.includes(day.value)
        return (
          <button
            key={day.value}
            type="button"
            aria-pressed={selected}
            onClick={() => onToggle(day.value)}
            className={cn(
              'flex h-10 flex-1 items-center justify-center rounded-md border text-sm transition-colors',
              selected
                ? 'border-pont-01 font-semibold text-pont-01'
                : 'border-stroke-01 text-pont-grey hover:text-pont-02',
            )}
          >
            {day.label}
          </button>
        )
      })}
    </div>
  )
}

// 매월 반복 날짜(1~31일) 선택 (Figma 달력 모양, 선택 시 pont-01 원)
export function MonthDayPicker({
  value,
  onToggle,
}: {
  value: number[]
  onToggle: (day: number) => void
}) {
  return (
    <div className="grid grid-cols-7 gap-y-1">
      {Array.from({ length: 31 }, (_, i) => i + 1).map((day) => {
        const selected = value.includes(day)
        return (
          <button
            key={day}
            type="button"
            aria-pressed={selected}
            onClick={() => onToggle(day)}
            className={cn(
              'mx-auto flex size-7 items-center justify-center rounded-full text-xs transition-colors',
              selected
                ? 'bg-pont-01 font-semibold text-white'
                : 'text-pont-01 hover:bg-back-02',
            )}
          >
            {day}
          </button>
        )
      })}
    </div>
  )
}

// 루틴 반복 종류 ↔ 화면 문구
export const REPEAT_LABEL = {
  DAILY: '매일',
  WEEKLY: '매주',
  MONTHLY: '매월',
} as const

export type RoutineRepeatLabel =
  (typeof REPEAT_LABEL)[keyof typeof REPEAT_LABEL]

export const REPEAT_LABELS = Object.values(REPEAT_LABEL)

export function labelToRepeatType(label: string) {
  const entry = Object.entries(REPEAT_LABEL).find(([, l]) => l === label)
  return (entry?.[0] ?? 'DAILY') as keyof typeof REPEAT_LABEL
}

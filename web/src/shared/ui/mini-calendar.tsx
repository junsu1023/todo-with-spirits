import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useState } from 'react'
import { cn } from '@/lib/utils'

const WEEKDAYS = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT']

function toDateString(year: number, month: number, day: number) {
  return `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}

interface MiniCalendarProps {
  // 선택한 날짜 (YYYY-MM-DD)
  value: string
  onSelect: (date: string) => void
  className?: string
}

// 디자인 리뉴얼(Figma OOW 일정 추가) 날짜 선택 달력: 선택 pont-01 원, 오늘 key-01-b 글씨
export function MiniCalendar({
  value,
  onSelect,
  className,
}: MiniCalendarProps) {
  const [view, setView] = useState(() => {
    const base = value ? new Date(`${value}T00:00:00`) : new Date()
    return { year: base.getFullYear(), month: base.getMonth() }
  })

  const today = new Date()
  const todayStr = toDateString(
    today.getFullYear(),
    today.getMonth(),
    today.getDate(),
  )
  const firstWeekday = new Date(view.year, view.month, 1).getDay()
  const daysInMonth = new Date(view.year, view.month + 1, 0).getDate()

  const moveMonth = (diff: number) =>
    setView(({ year, month }) => {
      const next = new Date(year, month + diff, 1)
      return { year: next.getFullYear(), month: next.getMonth() }
    })

  return (
    <div className={cn('flex flex-col gap-2', className)}>
      <div className="flex items-center justify-between">
        <span className="text-sm font-semibold text-pont-01">
          {view.year !== today.getFullYear() && `${view.year}년 `}
          {view.month + 1}월
        </span>
        <div className="flex gap-1 text-pont-01">
          <button
            type="button"
            onClick={() => moveMonth(-1)}
            className="flex size-6 items-center justify-center rounded-full hover:bg-back-02"
            aria-label="이전 달"
          >
            <ChevronLeft size={16} />
          </button>
          <button
            type="button"
            onClick={() => moveMonth(1)}
            className="flex size-6 items-center justify-center rounded-full hover:bg-back-02"
            aria-label="다음 달"
          >
            <ChevronRight size={16} />
          </button>
        </div>
      </div>

      <div className="grid grid-cols-7 gap-y-1">
        {WEEKDAYS.map((d) => (
          <span
            key={d}
            className="py-1 text-center text-[10px] font-medium text-pont-02"
          >
            {d}
          </span>
        ))}
        {Array.from({ length: firstWeekday }, (_, i) => (
          // biome-ignore lint/suspicious/noArrayIndexKey: 앞쪽 빈 칸
          <span key={`blank-${i}`} />
        ))}
        {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((day) => {
          const dateStr = toDateString(view.year, view.month, day)
          const isSelected = dateStr === value
          const isToday = dateStr === todayStr
          return (
            <button
              key={day}
              type="button"
              onClick={() => onSelect(dateStr)}
              className={cn(
                'mx-auto flex size-7 items-center justify-center rounded-full text-xs transition-colors',
                isSelected
                  ? 'bg-pont-01 font-semibold text-white'
                  : isToday
                    ? 'font-semibold text-key-01-b hover:bg-back-02'
                    : 'text-pont-01 hover:bg-back-02',
              )}
            >
              {day}
            </button>
          )
        })}
      </div>
    </div>
  )
}

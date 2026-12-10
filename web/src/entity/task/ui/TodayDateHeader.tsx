import { useQuery } from '@tanstack/react-query'
import { ChevronDown, ChevronUp } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ROUTES } from '@/shared/routes'
import { getTaskCalendar } from '../api/query'

// 할 일·루틴 구분 점이 빠지면서 사용 안 함
// import { isRoutine } from '../model/repeat'

const WEEKDAYS = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT']
const WEEKDAYS_KO = [
	'일요일',
	'월요일',
	'화요일',
	'수요일',
	'목요일',
	'금요일',
	'토요일',
]

function getWeekDates(base: Date): Date[] {
	const sunday = new Date(base)
	sunday.setDate(base.getDate() - base.getDay())
	return Array.from({ length: 7 }, (_, i) => {
		const d = new Date(sunday)
		d.setDate(sunday.getDate() + i)
		return d
	})
}

function toDateString(date: Date) {
	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	return `${y}-${m}-${d}`
}

function toKey(date: Date) {
	return `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`
}

function formatHeader(date: Date) {
	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	return `${y}. ${m}. ${d} (${WEEKDAYS_KO[date.getDay()]})`
}

interface TodayDateHeaderProps {
	selectedDate: Date
	onDateChange: (date: Date) => void
}

export function TodayDateHeader({
	selectedDate,
	onDateChange,
}: TodayDateHeaderProps) {
	const [isExpanded, setIsExpanded] = useState(true)

	const today = new Date()
	const todayKey = toKey(today)
	const selectedKey = toKey(selectedDate)
	const weekDates = getWeekDates(selectedDate)

	const from = toDateString(weekDates[0])
	const to = toDateString(weekDates[6])

	const { data: calendarData } = useQuery({
		queryKey: ['task', 'calendar', from, to],
		queryFn: () => getTaskCalendar({ from, to }),
		enabled: isExpanded,
	})

	const items =
		calendarData?.result === 'success' ? calendarData.detail.items : []

	// 디자인 리뉴얼(Figma 캘린더): 할 일·루틴 구분 점(sky·lime) 대신
	// 일정이 있으면 분홍 점 하나, 중요 일정이 있으면 '중요 N' 배지
	// 이전 구분 점: if (isRoutine(item)) hasRoutine = true else hasTodo = true
	const dotMap = items.reduce<
		Record<string, { hasTask: boolean; importantCount: number }>
	>((acc, item) => {
		const dateStr = item.occurrenceDate
		if (!dateStr) return acc
		if (!acc[dateStr]) acc[dateStr] = { hasTask: false, importantCount: 0 }
		acc[dateStr].hasTask = true
		if (item.isImportant) acc[dateStr].importantCount += 1
		return acc
	}, {})

	const navigate = useNavigate()

	return (
		<div className="flex flex-col gap-3">
			{/* 헤더 행 */}
			<div className="flex items-center justify-between">
				<button
					type="button"
					onClick={() => setIsExpanded((e) => !e)}
					className="flex items-center gap-2 hover:opacity-70"
				>
					<span className="text-xl font-bold text-pont-01">
						{formatHeader(selectedDate)}
					</span>
					{isExpanded ? (
						<ChevronUp size={20} className="text-pont-02" />
					) : (
						<ChevronDown size={20} className="text-pont-02" />
					)}
				</button>
				<button
					type="button"
					className="text-sm text-pont-02 transition-colors hover:text-pont-01"
					onClick={() => navigate(ROUTES.PLAN)}
				>
					플랜 전체 보기
				</button>
			</div>

			{/* 주간 캘린더 */}
			{isExpanded && (
				<div className="flex justify-between px-2">
					{weekDates.map((date) => {
						const key = toKey(date)
						const dateStr = toDateString(date)
						const isSelected = key === selectedKey
						const isToday = key === todayKey
						const dayDots = dotMap[dateStr]

						return (
							<button
								key={key}
								type="button"
								onClick={() => onDateChange(new Date(date))}
								className="flex flex-col items-center gap-1.5"
							>
								<span className="text-xs font-medium text-pont-02">
									{WEEKDAYS[date.getDay()]}
								</span>
								<div
									className={`flex h-10 w-9 items-center justify-center rounded-lg text-sm font-semibold transition-colors ${
										isSelected
											? 'bg-key-01 text-white'
											: isToday
												? 'border-2 border-key-01 text-key-01-b'
												: 'text-pont-01 hover:bg-back-02'
									}`}
								>
									{date.getDate()}
								</div>
								<div className="flex h-1.5 gap-0.5">
									{dayDots?.hasTask && (
										<div className="h-1.5 w-1.5 rounded-full bg-key-02-b" />
									)}
								</div>
								{/* 중요 배지: 자리를 잡아 둬서 배지가 있는 날과 없는 날의 높이를 맞춘다 */}
								<span
									className={`h-4 rounded-sm px-1 text-[10px] leading-4 ${
										dayDots?.importantCount
											? 'bg-key-02-op text-key-02-b'
											: 'invisible'
									}`}
								>
									중요 {dayDots?.importantCount ?? 0}
								</span>
							</button>
						)
					})}
				</div>
			)}
		</div>
	)
}

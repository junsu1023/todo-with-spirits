import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
	CalendarClock,
	ChevronLeft,
	ChevronRight,
	Frown,
	Pencil,
	Plus,
	Search,
	Star,
	Trash2,
} from 'lucide-react'
import { useState } from 'react'
import { toast } from 'sonner'
import type { CalendarItem } from '@/entity/task'
import { getTaskCalendar, isRoutine } from '@/entity/task'
// 카테고리 선택이 빠지면서 사용 안 함
// import type { Category } from '@/entity/task/model/type'
import { PlanItemForm } from '@/feature/task'
import {
	completeTask,
	createTask,
	deleteTasks,
	postponeTask,
	uncompleteTask,
	updateTask,
} from '@/feature/task/api/mutate'
import { getPostponeErrorMessage } from '@/feature/task/model/postponeErrorMessage'
import type {
	DayOfWeek,
	ItemType,
	PlanItem,
} from '@/feature/task/model/type'
import { toRoutineUpdate, toScheduleUpdate } from '@/feature/task/model/update'
import { addDays, calcDday, formatDday } from '@/shared/lib/dday'
import { Card } from '@/shared/ui/card'
import { DropdownSelect } from '@/shared/ui/dropdown-select'

// ─── Types ───────────────────────────────────────────────────────────────────

type PlanTab = '전체' | 'To do' | '루틴'

// ─── Helpers ─────────────────────────────────────────────────────────────────

function toDateString(date: Date) {
	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	return `${y}-${m}-${d}`
}

// 카테고리·공개 상태·메모는 할 일 API에서 제거됨 (entity/task/model/type.ts 참고)
// todo: 백엔드에서 다시 제공하면 주석 해제
// const CATEGORY_LABEL: Partial<Record<string, string>> = {
// 	FINANCE: '금융',
// 	GROWTH: '자기계발',
// 	HEALTH: '건강',
// 	HOBBY: '취미',
// 	RELATIONSHIP: '인간관계/약속',
// 	WORK: '업무/커리어',
// 	ETC: '기타',
// }
//
// const LABEL_TO_CATEGORY: Record<string, Category> = {
// 	금융: 'FINANCE',
// 	자기계발: 'GROWTH',
// 	건강: 'HEALTH',
// 	취미: 'HOBBY',
// 	'인간관계/약속': 'RELATIONSHIP',
// 	'업무/커리어': 'WORK',
// 	기타: 'ETC',
// }

function toPlanItem(item: CalendarItem): PlanItem {
	const target = new Date(item.occurrenceDate)
	const dday = calcDday(item.occurrenceDate)

	const weekdays = ['일', '월', '화', '수', '목', '금', '토']
	const y = String(target.getFullYear()).slice(2)
	const m = String(target.getMonth() + 1).padStart(2, '0')
	const d = String(target.getDate()).padStart(2, '0')
	const dateLabel = `${y}. ${m}. ${d} (${weekdays[target.getDay()]})`

	// const categoryLabel = item.category
	// 	? CATEGORY_LABEL[item.category]
	// 	: undefined
	// const tags = categoryLabel ? [categoryLabel] : []

	const repeatType =
		item.repeatType === 'DAILY' ||
		item.repeatType === 'WEEKLY' ||
		item.repeatType === 'MONTHLY'
			? item.repeatType
			: undefined

	return {
		id: item.taskId,
		type: isRoutine(item) ? 'routine' : 'todo',
		title: item.title,
		starred: item.isImportant,
		completed: item.isCompleted,
		dday,
		dateLabel,
		date: item.occurrenceDate,
		// 할 일의 시간 (HH:mm). 없으면 수정 폼이 시간 없음으로 열려 저장 시 하루 종일로 바뀐다
		// 루틴은 시간을 쓰지 않는다
		time:
			!isRoutine(item) && !item.isAllDay && item.endTime
				? item.endTime.slice(0, 5)
				: undefined,
		// category: categoryLabel,
		repeatType,
		repeatDaysOfWeek: item.repeatDaysOfWeek,
		repeatDaysOfMonth: item.repeatDaysOfMonth,
		excludeHolidays: item.excludeHoliday,
		// memo: item.memo ?? undefined,
		// tags,
	}
}

const WEEKDAYS = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT']

// ─── Calendar ─────────────────────────────────────────────────────────────────

interface PlanCalendarProps {
	selectedDate: Date
	onDateChange: (date: Date) => void
}

function PlanCalendar({ selectedDate, onDateChange }: PlanCalendarProps) {
	const [current, setCurrent] = useState(() => {
		const t = new Date()
		return new Date(t.getFullYear(), t.getMonth(), 1)
	})

	const year = current.getFullYear()
	const month = current.getMonth()

	const firstWeekday = new Date(year, month, 1).getDay()
	const daysInMonth = new Date(year, month + 1, 0).getDate()
	const prevMonthDays = new Date(year, month, 0).getDate()

	const today = new Date()

	const from = `${year}-${String(month + 1).padStart(2, '0')}-01`
	const to = `${year}-${String(month + 1).padStart(2, '0')}-${String(daysInMonth).padStart(2, '0')}`

	const { data } = useQuery({
		queryKey: ['task', 'calendar', from, to],
		queryFn: () => getTaskCalendar({ from, to }),
	})

	const calItems = data?.result === 'success' ? data.detail.items : []
	const dotMap = calItems.reduce<
		Record<string, { hasTodo: boolean; hasRoutine: boolean }>
	>((acc, item) => {
		const dateStr = item.occurrenceDate
		if (!dateStr) return acc
		if (!acc[dateStr]) acc[dateStr] = { hasTodo: false, hasRoutine: false }
		if (isRoutine(item)) acc[dateStr].hasRoutine = true
		else acc[dateStr].hasTodo = true
		return acc
	}, {})

	type Cell =
		| { kind: 'prev'; day: number }
		| { kind: 'cur'; day: number }
		| { kind: 'next'; day: number }

	const cells: Cell[] = []
	for (let i = firstWeekday - 1; i >= 0; i--)
		cells.push({ kind: 'prev', day: prevMonthDays - i })
	for (let d = 1; d <= daysInMonth; d++) cells.push({ kind: 'cur', day: d })
	const remaining = 7 - (cells.length % 7)
	if (remaining < 7)
		for (let d = 1; d <= remaining; d++) cells.push({ kind: 'next', day: d })

	const isTodayCell = (day: number) =>
		today.getFullYear() === year &&
		today.getMonth() === month &&
		today.getDate() === day

	const isSelectedCell = (day: number) =>
		selectedDate.getFullYear() === year &&
		selectedDate.getMonth() === month &&
		selectedDate.getDate() === day

	const WEEKDAYS_KO = ['일', '월', '화', '수', '목', '금', '토']
	const headerLabel = `${selectedDate.getFullYear()}. ${String(selectedDate.getMonth() + 1).padStart(2, '0')}. ${String(selectedDate.getDate()).padStart(2, '0')} (${WEEKDAYS_KO[selectedDate.getDay()]}요일)`

	return (
		<div className="flex flex-col gap-5">
			{/* Month navigation */}
			<div className="flex items-center justify-between">
				<span className="text-xl font-bold text-pont-01">{headerLabel}</span>
				<div className="flex gap-1">
					<button
						type="button"
						onClick={() => setCurrent(new Date(year, month - 1, 1))}
						className="flex h-8 w-8 items-center justify-center rounded-full text-pont-02 hover:bg-back-02"
					>
						<ChevronLeft size={18} />
					</button>
					<button
						type="button"
						onClick={() => setCurrent(new Date(year, month + 1, 1))}
						className="flex h-8 w-8 items-center justify-center rounded-full text-pont-02 hover:bg-back-02"
					>
						<ChevronRight size={18} />
					</button>
				</div>
			</div>

			{/* Grid */}
			<div className="grid grid-cols-7 gap-y-1">
				{WEEKDAYS.map((d) => (
					<div
						key={d}
						className="py-1 text-center text-xs font-medium text-pont-02"
					>
						{d}
					</div>
				))}

				{cells.map((cell, idx) => {
					const isCur = cell.kind === 'cur'
					const todayMark = isCur && isTodayCell(cell.day)
					const selectedMark = isCur && isSelectedCell(cell.day)
					const dateKey = isCur
						? `${year}-${String(month + 1).padStart(2, '0')}-${String(cell.day).padStart(2, '0')}`
						: ''
					const dayDots = isCur ? dotMap[dateKey] : undefined

					return (
						<div
							// biome-ignore lint/suspicious/noArrayIndexKey: static grid
							key={idx}
							className="flex flex-col items-center gap-0.5 py-1"
						>
							<button
								type="button"
								disabled={!isCur}
								onClick={() => {
									if (isCur) onDateChange(new Date(year, month, cell.day))
								}}
								className={`flex h-7 w-7 items-center justify-center rounded-full text-sm ${
									!isCur
										? 'cursor-default text-pont-grey'
										: todayMark
											? 'bg-key-01 font-semibold text-white'
											: selectedMark
												? 'border-2 border-key-01 font-semibold text-key-01-b'
												: 'font-medium text-pont-01 hover:bg-back-02'
								}`}
							>
								{cell.day}
							</button>
							{(dayDots?.hasTodo || dayDots?.hasRoutine) && (
								<div className="flex gap-0.5">
									{dayDots?.hasTodo && (
										<div
											className="h-1.5 w-1.5 rounded-full bg-sub-01"
										/>
									)}
									{dayDots?.hasRoutine && (
										<div
											className="h-1.5 w-1.5 rounded-full bg-key-01"
										/>
									)}
								</div>
							)}
						</div>
					)
				})}
			</div>
		</div>
	)
}

// ─── Task List ────────────────────────────────────────────────────────────────

// 디자인 리뉴얼: 할 일 = sub-01, 루틴 = key-01 (이전 #48CAD9·#B2F042는 deprecated)
const ACCENT: Record<ItemType, string> = {
	todo: 'bg-sub-01',
	routine: 'bg-key-01',
}

function DdayBadge({ dday }: { dday: number }) {
	const label = formatDday(dday)
	const isUrgent = dday === 0
	return (
		<span
			className={`shrink-0 text-sm font-bold ${isUrgent ? 'text-key-02-b' : dday < 0 ? 'text-pont-grey' : 'text-pont-02'}`}
		>
			{label}
		</span>
	)
}

const SORT_OPTIONS = ['마감 임박 순', '생성 순', '이름 순']

interface PlanTaskListProps {
	items: PlanItem[]
	onToggle: (id: number) => void
	onEdit: (id: number) => void
	onDelete: (id: number) => void
	onPostpone: (id: number) => void
	onAdd: () => void
}

function PlanTaskList({
	items,
	onToggle,
	onEdit,
	onDelete,
	onPostpone,
	onAdd,
}: PlanTaskListProps) {
	const [tab, setTab] = useState<PlanTab>('전체')
	const [hideCompleted, setHideCompleted] = useState(false)
	const [sortBy, setSortBy] = useState(SORT_OPTIONS[0])

	const TABS: PlanTab[] = ['전체', 'To do', '루틴']

	const filtered = items.filter((item) => {
		if (hideCompleted && item.completed) return false
		if (tab === 'To do') return item.type === 'todo'
		if (tab === '루틴') return item.type === 'routine'
		return true
	})

	return (
		<div className="flex min-h-0 flex-1 flex-col gap-4">
			{/* Tabs */}
			<div className="flex border-b border-stroke-01">
				{TABS.map((t) => (
					<button
						key={t}
						type="button"
						onClick={() => setTab(t)}
						className={`px-4 pb-2.5 text-sm font-medium transition-colors ${
							tab === t
								? 'border-b-2 border-key-01 text-pont-01'
								: 'text-pont-grey hover:text-pont-02'
						}`}
					>
						{t}
					</button>
				))}
			</div>

			{/* Controls */}
			<div className="flex items-center justify-between">
				<button
					type="button"
					onClick={() => setHideCompleted((h) => !h)}
					className={`text-sm transition-colors ${hideCompleted ? 'text-pont-01' : 'text-pont-grey'}`}
				>
					{hideCompleted ? '완료까지 보이기' : '완료 숨기기'}
				</button>
				<DropdownSelect
					options={SORT_OPTIONS}
					value={sortBy}
					onChange={setSortBy}
				/>
			</div>

			{/* Item list */}
			<div className="flex min-h-0 flex-1 flex-col gap-3 overflow-y-auto pb-1">
				{filtered.length === 0 && (
					<div className="flex flex-1 flex-col items-center justify-center gap-2 py-12 text-pont-02">
						{/* 모바일 시안의 빈 상태 아이콘 (이전: '미정' 큰 글씨) */}
						<Frown size={40} strokeWidth={1.5} />
						<span className="text-sm">
							{tab === 'To do'
								? '이 날의 할 일이 없어요'
								: tab === '루틴'
									? '이 날의 루틴이 없어요'
									: '이 날의 일정이 없어요'}
						</span>
					</div>
				)}
				{filtered.map((item) => (
					<div
						key={item.id}
						className="group flex gap-0 overflow-hidden rounded-md bg-white ring-1 ring-stroke-01 transition-shadow hover:shadow-sm"
					>
						{/* Left accent bar */}
						<div
							className={`w-1 shrink-0 ${ACCENT[item.type]}`}
						/>

						{/* Content */}
						<div
							className="flex flex-1 flex-col gap-1.5 px-4 py-3"
						>
							{/* Title row */}
							<div className="flex items-center gap-2">
								<button
									type="button"
									onClick={() => onToggle(item.id)}
									// 모바일 시안: 원형 체크 (이전: 사각 체크박스)
									className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border-[1.5px] transition-colors ${
										item.completed
											? 'border-pont-01 bg-pont-01'
											: 'border-pont-grey'
									}`}
								>
									{item.completed && (
										<svg
											viewBox="0 0 10 8"
											fill="none"
											className="h-3 w-3"
											aria-hidden="true"
										>
											<title>checked</title>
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
								<span
									className={`flex-1 font-medium ${
										item.completed
											? 'text-pont-grey line-through'
											: 'text-pont-01'
									}`}
								>
									{item.title}
								</span>
								{item.starred && (
									<Star size={14} className="fill-key-02-b text-key-02-b" />
								)}
								<DdayBadge dday={item.dday} />
							</div>

							{/* Date */}
							<span className="text-xs text-pont-02">{item.dateLabel}</span>

							{/* Memo는 API에서 제거됨
							<span className="text-xs text-gray-400">
								{item.memo ?? '(메모 없음)'}
							</span>
							*/}
							<div className="flex justify-between">
								{/* Tags (카테고리)는 API에서 제거됨
								{item.tags.length > 0 && (
									<div className="flex flex-wrap gap-1.5">
										{item.tags.map((tag) => (
											<span
												key={tag}
												className="rounded-full flex items-center bg-gray-100 px-2.5 py-0.5 text-xs text-gray-500"
											>
												{tag}
											</span>
										))}
									</div>
								)}
								*/}
								<div className="flex items-center gap-1 opacity-0 transition-opacity group-hover:opacity-100">
									<button
										type="button"
										onClick={() => onPostpone(item.id)}
										className="flex h-7 w-7 items-center justify-center rounded-lg text-pont-02 transition-colors hover:bg-back-02 hover:text-pont-01"
										aria-label="미루기"
									>
										<CalendarClock size={14} />
									</button>
									<button
										type="button"
										onClick={() => onEdit(item.id)}
										className="flex h-7 w-7 items-center justify-center rounded-lg text-pont-02 transition-colors hover:bg-back-02 hover:text-pont-01"
										aria-label="수정"
									>
										<Pencil size={14} />
									</button>
									<button
										type="button"
										onClick={() => onDelete(item.id)}
										className="flex h-7 w-7 items-center justify-center rounded-lg text-pont-02 transition-colors hover:bg-key-02-op hover:text-sub-02"
										aria-label="삭제"
									>
										<Trash2 size={14} />
									</button>
								</div>
							</div>
						</div>
					</div>
				))}
			</div>

			{/* 추가 버튼 */}
			<button
				type="button"
				onClick={onAdd}
				className="flex w-full items-center justify-center gap-1 rounded-md bg-key-01 py-3.5 text-sm font-semibold text-white transition-colors hover:bg-key-01-b"
			>
				<Plus size={15} />
				추가하기
			</button>
		</div>
	)
}

// ─── Page ─────────────────────────────────────────────────────────────────────

const BLANK_ITEM: PlanItem = {
	id: 0,
	type: 'todo',
	title: '',
	starred: false,
	completed: false,
	dday: 0,
	dateLabel: '',
	// tags: [],
}

export function PlanPage() {
	const [selectedDate, setSelectedDate] = useState(() => new Date())
	const [editingId, setEditingId] = useState<number | null>(null)
	const [isAdding, setIsAdding] = useState(false)

	const dateStr = toDateString(selectedDate)
	const queryClient = useQueryClient()

	const { data: dayData } = useQuery({
		queryKey: ['task', 'calendar', dateStr, dateStr],
		queryFn: () => getTaskCalendar({ from: dateStr, to: dateStr }),
	})

	const items =
		dayData?.result === 'success' ? dayData.detail.items.map(toPlanItem) : []

	const invalidateCalendar = () =>
		queryClient.invalidateQueries({
			queryKey: ['task', 'calendar', dateStr, dateStr],
		})

	const { mutate: complete } = useMutation({
		mutationFn: completeTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidateCalendar()
		},
	})

	const { mutate: uncomplete } = useMutation({
		mutationFn: uncompleteTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidateCalendar()
		},
	})

	// 할 일·루틴 모두 PATCH api/task/{taskId}
	const { mutate: updateMutate } = useMutation({
		mutationFn: updateTask,
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
				setEditingId(null)
			}
		},
	})

	const { mutate: deleteTasksMutate } = useMutation({
		mutationFn: deleteTasks,
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
			}
		},
	})

	// 할 일·루틴 모두 POST api/task (repeatType으로 구분)
	const { mutate: createMutate } = useMutation({
		mutationFn: createTask,
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
				setIsAdding(false)
			}
		},
	})

	const { mutate: postponeMutate } = useMutation({
		mutationFn: postponeTask,
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
			} else {
				toast.error(getPostponeErrorMessage(res.detail))
			}
		},
		onError: () => toast.error('미루기에 실패했어요. 잠시 후 다시 시도해주세요.'),
	})

	// todo: n일 미루기 또는 날짜 선택 UX/UI 필요 (현재는 1일 고정, 시간은 기존 값 유지)
	const handlePostpone = (id: number) => {
		const item = items.find((i) => i.id === id)
		if (!item?.date) return
		postponeMutate({
			taskId: id,
			// 루틴은 originalDate 필수 (변경 전 발생일)
			originalDate: item.type === 'routine' ? item.date : undefined,
			newDate: addDays(item.date, 1),
		})
	}

	const handleDelete = (id: number) => {
		deleteTasksMutate({ taskIds: [id] })
	}

	const toggleCompleted = (id: number) => {
		const item = items.find((i) => i.id === id)
		// 서버 완료 API는 date 필수
		if (!item?.date) return
		const vars = { taskId: id, date: item.date }
		if (item.completed) uncomplete(vars)
		else complete(vars)
	}

	const editingItem =
		editingId !== null ? items.find((i) => i.id === editingId) : undefined

	const handleSave = (updated: PlanItem) => {
		if (editingId === null) {
			if (updated.type === 'todo' && updated.date) {
				const endDateTime = updated.time
					? `${updated.date}T${updated.time}`
					: `${updated.date}T23:59:59`
				createMutate({
					title: updated.title,
					isAllDay: !updated.time,
					// startDatetime: `${updated.date}T00:00:00`,
					endDateTime,
					isImportant: updated.starred,
					repeatType: 'NONE',
					// category: updated.category
					// 	? (LABEL_TO_CATEGORY[updated.category] ?? 'NONE')
					// 	: 'NONE',
					// isPublic: updated.isPublic ?? false,
					// memo: updated.memo,
				})
				return
			}
			if (updated.type === 'routine' && updated.repeatType) {
				createMutate({
					title: updated.title,
					isImportant: updated.starred,
					repeatType: updated.repeatType,
					...(updated.repeatDaysOfWeek?.length && {
						repeatDaysOfWeek: updated.repeatDaysOfWeek as DayOfWeek[],
					}),
					...(updated.repeatDaysOfMonth?.length && {
						repeatDaysOfMonth: updated.repeatDaysOfMonth,
					}),
					// isPublic: updated.isPublic ?? false,
					// memo: updated.memo,
				})
				return
			}
			setIsAdding(false)
			return
		}

		// PlanItem에 없는 값(알림, 반복 종료일)은 조회 원본에서 가져와 그대로 보낸다 (안 보내면 서버에서 지워짐)
		const original =
			dayData?.result === 'success'
				? dayData.detail.items.find((i) => i.taskId === updated.id)
				: undefined

		if (original && updated.type === 'todo' && updated.date) {
			const endDateTime = updated.time
				? `${updated.date}T${updated.time}`
				: `${updated.date}T23:59:59`
			updateMutate(
				toScheduleUpdate(original, {
					title: updated.title,
					endDateTime,
					isAllDay: !updated.time,
					isImportant: updated.starred,
					// category: updated.category
					// 	? (LABEL_TO_CATEGORY[updated.category] ?? 'NONE')
					// 	: 'NONE',
					// isPublic: updated.isPublic ?? false,
					// memo: updated.memo,
				}),
			)
			return
		}

		if (original && updated.type === 'routine' && updated.repeatType) {
			updateMutate(
				toRoutineUpdate(original, {
					title: updated.title,
					isImportant: updated.starred,
					repeatType: updated.repeatType,
					repeatDaysOfWeek:
						updated.repeatType === 'WEEKLY'
							? (updated.repeatDaysOfWeek as DayOfWeek[])
							: undefined,
					repeatDaysOfMonth:
						updated.repeatType === 'MONTHLY'
							? updated.repeatDaysOfMonth
							: undefined,
					// category: updated.category
					// 	? (LABEL_TO_CATEGORY[updated.category] ?? 'NONE')
					// 	: 'NONE',
					// isPublic: updated.isPublic ?? false,
					excludeHoliday: updated.excludeHolidays ?? false,
					// memo: updated.memo,
				}),
			)
			return
		}

		setEditingId(null)
		setIsAdding(false)
	}

	const handleCancel = () => {
		setEditingId(null)
		setIsAdding(false)
	}

	return (
		<main className="flex h-screen flex-col overflow-hidden bg-back-01 p-6">
			<div className="flex min-h-0 flex-1 gap-6">
				{/* 좌: 검색 + 캘린더 */}
				<div className="flex w-[520px] shrink-0 flex-col gap-4">
					<div className="flex items-center gap-3 rounded-md bg-white px-4 py-3 ring-1 ring-stroke-01">
						<input
							type="text"
							placeholder="플랜 검색하기"
							className="flex-1 bg-transparent text-sm text-pont-01 outline-none placeholder:text-pont-grey"
						/>
						<Search size={18} className="shrink-0 text-pont-01" />
					</div>
					<Card className="flex-1 overflow-y-auto p-6 ring-stroke-01">
						<PlanCalendar
							selectedDate={selectedDate}
							onDateChange={setSelectedDate}
						/>
					</Card>
				</div>

				{/* 우: 목록 or 수정/추가 폼 */}
				<Card className="flex min-h-0 flex-1 flex-col p-6 ring-stroke-01">
					{editingItem || isAdding ? (
						<PlanItemForm
							item={editingItem ?? BLANK_ITEM}
							onSave={handleSave}
							onCancel={handleCancel}
							mode={isAdding ? 'create' : 'edit'}
						/>
					) : (
						<PlanTaskList
							items={items}
							onToggle={toggleCompleted}
							onEdit={setEditingId}
							onDelete={handleDelete}
							onPostpone={handlePostpone}
							onAdd={() => setIsAdding(true)}
						/>
					)}
				</Card>
			</div>
		</main>
	)
}

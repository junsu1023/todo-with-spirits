//todo: 컴포넌트 분리 필요
import { Accordion } from '@base-ui/react/accordion'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Frown, Star } from 'lucide-react'
import { useState } from 'react'
import { toast } from 'sonner'
import { getTaskCalendar } from '@/entity/task/api/query'
import { isRoutine } from '@/entity/task/model/repeat'
import type { CalendarItem, RepeatType } from '@/entity/task/model/type'
import {
	completeTask,
	deleteTasks,
	postponeTask,
	uncompleteTask,
	updateTask,
} from '../api/mutate'
import { getPostponeErrorMessage } from '../model/postponeErrorMessage'
import { toRoutineUpdate, toScheduleUpdate } from '../model/update'
import { TaskEditForm } from './TaskEditForm'
import { TaskInputDock } from './TaskInputDock'
import { TaskItem } from './TaskItem'
import { addDays } from '@/shared/lib/dday'
import { Card } from '@/shared/ui/card'
import { Dialog, DialogPopup } from '@/shared/ui/dialog'

type DisplayRepeatType = '매일' | '매주' | '매월'

const REPEAT_MAP: Record<RepeatType, DisplayRepeatType | null> = {
	NONE: null,
	DAILY: '매일',
	WEEKLY: '매주',
	MONTHLY: '매월',
	YEARLY: null,
}

type MainTab = 'todo' | 'completed'

function formatRepeat(repeatType: RepeatType | undefined) {
	if (!repeatType) return ''
	return REPEAT_MAP[repeatType] ?? ''
}

interface TodayTodoCardProps {
	selectedDate: Date
}

function toDateString(date: Date) {
	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	return `${y}-${m}-${d}`
}

export function TodayTodoCard({ selectedDate }: TodayTodoCardProps) {
	const dateStr = toDateString(selectedDate)

	const { data: dayData } = useQuery({
		queryKey: ['task', 'calendar', dateStr, dateStr],
		queryFn: () => getTaskCalendar({ from: dateStr, to: dateStr }),
	})

	const queryClient = useQueryClient()
	const [mainTab, setMainTab] = useState<MainTab>('todo')

	const allItems = dayData?.result === 'success' ? dayData.detail.items : []
	const apiTodos = allItems.filter((i) => !isRoutine(i))
	const apiRoutines = allItems.filter(isRoutine)

	const displayedTodos =
		mainTab === 'todo' ? apiTodos : apiTodos.filter((t) => t.isCompleted)
	const displayedRoutines =
		mainTab === 'todo' ? apiRoutines : apiRoutines.filter((r) => r.isCompleted)

	const invalidate = () =>
		queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })

	const { mutate: completeItem } = useMutation({
		mutationFn: completeTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidate()
		},
	})
	const { mutate: uncompleteItem } = useMutation({
		mutationFn: uncompleteTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidate()
		},
	})

	const { mutate: deleteTask } = useMutation({
		mutationFn: deleteTasks,
		onSuccess: (res) => {
			if (res.result === 'success') invalidate()
		},
	})

	const { mutate: postponeItem } = useMutation({
		mutationFn: postponeTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidate()
			else toast.error(getPostponeErrorMessage(res.detail))
		},
		onError: () => toast.error('미루기에 실패했어요. 잠시 후 다시 시도해주세요.'),
	})

	// todo: n일 미루기 또는 날짜 선택 UX/UI 필요 (현재는 1일 고정, 시간은 기존 값 유지)
	const handlePostpone = (item: CalendarItem) =>
		postponeItem({
			taskId: item.taskId,
			// 루틴은 originalDate 필수 (변경 전 발생일)
			originalDate: isRoutine(item) ? item.occurrenceDate : undefined,
			newDate: addDays(item.occurrenceDate, 1),
		})

	const { mutate: toggleImportant } = useMutation({
		mutationFn: updateTask,
		onSuccess: (res) => {
			if (res.result === 'success') invalidate()
		},
	})

	// 기존 값(날짜·시간·알림·반복)을 그대로 담아 중요 값만 바꾼다 (안 보낸 값은 서버에서 지워짐)
	const handleToggleImportant = (item: CalendarItem) => {
		const overrides = { isImportant: !item.isImportant }
		toggleImportant(
			isRoutine(item)
				? toRoutineUpdate(item, overrides)
				: toScheduleUpdate(item, overrides),
		)
	}

	// 할 일·루틴 공통 별 버튼 (루틴 중요 표시는 서버 할 일·루틴 API 통합 후 지원)
	const renderImportant = (item: CalendarItem) => (
		<button
			type="button"
			onClick={(e) => {
				e.stopPropagation()
				handleToggleImportant(item)
			}}
			aria-label={item.isImportant ? '중요 해제' : '중요 표시'}
			className="shrink-0"
		>
			<Star
				size={16}
				className={
					item.isImportant
						? 'fill-key-02-b text-key-02-b'
						: 'text-pont-grey hover:text-pont-02'
				}
			/>
		</button>
	)

	const [editingItem, setEditingItem] = useState<CalendarItem | null>(null)

	const openEdit = (item: CalendarItem) => setEditingItem(item)

	return (
		<>
			<Card className="flex min-h-0 flex-1 flex-col gap-5 overflow-hidden p-6 ring-stroke-01">
				{/* 헤더 */}
				<div className="flex items-center justify-between">
					<h2 className="text-xl font-bold text-pont-01">Plan</h2>
					<div className="flex rounded-full bg-back-02 p-1">
						{(['todo', 'completed'] as MainTab[]).map((tab) => (
							<button
								key={tab}
								type="button"
								onClick={() => setMainTab(tab)}
								className={`rounded-full px-4 py-1.5 text-sm font-medium transition-colors ${
									mainTab === tab
										? 'bg-white text-pont-01 shadow-sm'
										: 'text-pont-grey hover:text-pont-02'
								}`}
							>
								{tab === 'todo' ? 'To-do' : 'Completed'}
							</button>
						))}
					</div>
				</div>

				{/* To do + 루틴 2열 */}
				<div className="flex min-h-0 flex-1 gap-6 overflow-y-auto">
					{/* 할 일 */}
					<div className="flex flex-1 flex-col gap-4">
						<p className="font-semibold text-pont-01">To do</p>
						{displayedTodos.length === 0 && (
							<div className="flex flex-col items-center gap-1 py-6 text-pont-02">
								{/* 모바일 시안의 빈 상태 아이콘 (이전: '미정' 큰 글씨) */}
								<Frown size={32} strokeWidth={1.5} />
								<span className="text-xs">
									{mainTab === 'todo'
										? '이 날의 할 일이 없어요'
										: '완료된 할 일이 없어요'}
								</span>
							</div>
						)}
						<Accordion.Root multiple className="flex flex-col gap-3">
							{displayedTodos.map((todo) => (
								<TaskItem
									key={todo.taskId}
									value={String(todo.taskId)}
									title={todo.title}
									isCompleted={todo.isCompleted}
									onToggle={() =>
										todo.isCompleted
											? uncompleteItem({ taskId: todo.taskId, date: dateStr })
											: completeItem({ taskId: todo.taskId, date: dateStr })
									}
									onPostpone={() => handlePostpone(todo)}
									onEdit={() => openEdit(todo)}
									onDelete={() => deleteTask({ taskIds: [todo.taskId] })}
									subtitle={
										!todo.isAllDay && todo.endTime ? (
											<span className="text-xs text-pont-02">
												{todo.endTime.slice(0, 5)}
											</span>
										) : undefined
									}
									trailing={renderImportant(todo)}
								/>
							))}
						</Accordion.Root>
					</div>

					<div className="w-px bg-stroke-01" />

					{/* 루틴 */}
					<div className="flex flex-1 flex-col gap-4">
						<p className="font-semibold text-pont-01">루틴</p>
						{displayedRoutines.length === 0 && (
							<div className="flex flex-col items-center gap-1 py-6 text-pont-02">
								{/* 모바일 시안의 빈 상태 아이콘 (이전: '미정' 큰 글씨) */}
								<Frown size={32} strokeWidth={1.5} />
								<span className="text-xs">
									{mainTab === 'todo'
										? '이 날의 루틴이 없어요'
										: '완료한 루틴이 없어요'}
								</span>
							</div>
						)}
						<Accordion.Root multiple className="flex flex-col gap-3">
							{displayedRoutines.map((routine) => (
								<TaskItem
									key={routine.taskId}
									value={String(routine.taskId)}
									title={routine.title}
									isCompleted={routine.isCompleted}
									onToggle={() =>
										routine.isCompleted
											? uncompleteItem({
													taskId: routine.taskId,
													date: dateStr,
												})
											: completeItem({ taskId: routine.taskId, date: dateStr })
									}
									onPostpone={() => handlePostpone(routine)}
									onEdit={() => openEdit(routine)}
									onDelete={() => deleteTask({ taskIds: [routine.taskId] })}
									subtitle={
										<span className="text-xs text-pont-02">
											{formatRepeat(routine.repeatType)}
										</span>
									}
									trailing={renderImportant(routine)}
								/>
							))}
						</Accordion.Root>
					</div>
				</div>

				{/* 입력 도크 */}
				<TaskInputDock dateStr={dateStr} />
			</Card>

			{/* 수정 모달 */}
			<Dialog
				open={editingItem !== null}
				onOpenChange={(open) => {
					if (!open) setEditingItem(null)
				}}
			>
				<DialogPopup className="max-w-md rounded-lg bg-back-01 ring-stroke-01">
					{editingItem && (
						<TaskEditForm
							item={editingItem}
							onSuccess={() => setEditingItem(null)}
							onCancel={() => setEditingItem(null)}
						/>
					)}
				</DialogPopup>
			</Dialog>
		</>
	)
}

import { useMutation, useQueryClient } from '@tanstack/react-query'
import { CalendarDays, Clock, Repeat, Star, X } from 'lucide-react'
import { useState } from 'react'
import { isRoutine as isRoutineItem } from '@/entity/task/model/repeat'
import type { CalendarItem } from '@/entity/task/model/type'
import { updateTask } from '@/feature/task/api/mutate'
import type { DayOfWeek } from '@/feature/task/model/type'
import {
	toRoutineRepeatType,
	toRoutineUpdate,
	toScheduleUpdate,
} from '@/feature/task/model/update'

import { DropdownSelect } from '@/shared/ui/dropdown-select'
import { MiniCalendar } from '@/shared/ui/mini-calendar'
import { TimeWheelPicker } from '@/shared/ui/time-wheel-picker'
import { ToggleSwitch } from '@/shared/ui/toggle-switch'
import {
	Checkbox,
	FormCard,
	FormRow,
	formatDateLabel,
	formatTimeLabel,
	labelToRepeatType,
	MonthDayPicker,
	REPEAT_LABEL,
	REPEAT_LABELS,
	WeekdayPicker,
} from './TaskFormParts'

// ─── Constants ────────────────────────────────────────────────────────────────

// 카테고리·공개 상태·메모는 할 일 API에서 제거됨 (entity/task/model/type.ts 참고)
// todo: 백엔드에서 다시 제공하면 주석 해제
// const CATEGORY_OPTIONS: { label: string; value: Category }[] = [
// 	{ label: '없음', value: 'NONE' },
// 	{ label: '업무/커리어', value: 'WORK' },
// 	{ label: '인간관계/약속', value: 'RELATIONSHIP' },
// 	{ label: '자기계발', value: 'GROWTH' },
// 	{ label: '건강', value: 'HEALTH' },
// 	{ label: '취미', value: 'HOBBY' },
// 	{ label: '금융', value: 'FINANCE' },
// 	{ label: '기타', value: 'ETC' },
// ]
//
// const CATEGORY_LABELS = CATEGORY_OPTIONS.map((o) => o.label)
// const labelToCategory = (label: string): Category =>
// 	CATEGORY_OPTIONS.find((o) => o.label === label)?.value ?? 'NONE'
// const categoryToLabel = (cat: Category): string =>
// 	CATEGORY_OPTIONS.find((o) => o.value === cat)?.label ?? '없음'
//
// const PUBLIC_OPTIONS = ['비공개', '공개']

// 요일 선택·체크박스·토글·행은 TaskFormParts와 shared/ui로 옮김 (디자인 리뉴얼)

// ─── TaskEditForm ─────────────────────────────────────────────────────────────

interface TaskEditFormProps {
	item: CalendarItem
	onSuccess: () => void
	onCancel: () => void
}

// 서버 응답에서 endDate가 빠져 할 일 날짜는 occurrenceDate를 쓴다
// function todayStr() {
// 	const d = new Date()
// 	return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
// }

export function TaskEditForm({
	item,
	onSuccess,
	onCancel,
}: TaskEditFormProps) {
	const queryClient = useQueryClient()

	const isRoutine = isRoutineItem(item)

	// common
	const [title, setTitle] = useState(item.title)
	// 카테고리·공개 상태·메모는 API에서 제거됨
	// const [category, setCategory] = useState<Category>(item.category ?? 'NONE')
	// const [isPublic, setIsPublic] = useState(item.isPublic ? '공개' : '비공개')
	// const [memo, setMemo] = useState(item.memo ?? '')

	// 중요 표시는 할 일·루틴 공통 (서버 할 일·루틴 API 통합 후 루틴도 지원)
	const [isImportant, setIsImportant] = useState(item.isImportant)

	// schedule only
	const [date, setDate] = useState(item.occurrenceDate)
	const [timeEnabled, setTimeEnabled] = useState(item.isAllDay === false)
	const [time, setTime] = useState(item.endTime?.slice(0, 5) ?? '00:00')

	// routine only
	const [repeatType, setRepeatType] = useState(toRoutineRepeatType(item))
	// 기존 반복 설정으로 채운다
	const [repeatDaysOfWeek, setRepeatDaysOfWeek] = useState<DayOfWeek[]>(
		(item.repeatDaysOfWeek ?? []) as DayOfWeek[],
	)
	const [repeatDaysOfMonth, setRepeatDaysOfMonth] = useState<number[]>(
		item.repeatDaysOfMonth ?? [],
	)
	const [excludeHolidays, setExcludeHolidays] = useState(
		item.excludeHoliday ?? false,
	)
	// 날짜 달력·시간 휠 중 펼친 것 (Figma: 행을 누르면 아래로 펼쳐진다)
	const [openPicker, setOpenPicker] = useState<'date' | 'time' | null>(null)
	const togglePicker = (picker: 'date' | 'time') =>
		setOpenPicker((prev) => (prev === picker ? null : picker))

	const invalidate = () => {
		queryClient.invalidateQueries({
			queryKey: ['task', 'calendar'],
		})
	}

	// 할 일·루틴 모두 PATCH api/task/{taskId}
	const { mutate: save, isPending } = useMutation({
		mutationFn: updateTask,
		onSuccess: (res) => {
			if (res.result === 'success') {
				invalidate()
				onSuccess()
			}
		},
	})

	const toggleDay = (day: DayOfWeek) =>
		setRepeatDaysOfWeek((prev) =>
			prev.includes(day) ? prev.filter((d) => d !== day) : [...prev, day],
		)

	const toggleDate = (d: number) =>
		setRepeatDaysOfMonth((prev) =>
			prev.includes(d) ? prev.filter((n) => n !== d) : [...prev, d],
		)

	const handleSave = () => {
		if (!title.trim()) return

		if (isRoutine) {
			if (repeatType === 'WEEKLY' && repeatDaysOfWeek.length === 0) return
			if (repeatType === 'MONTHLY' && repeatDaysOfMonth.length === 0) return
			// 화면에 없는 값(알림, 반복 종료일)은 기존 값을 그대로 보낸다
			save(
				toRoutineUpdate(item, {
					title: title.trim(),
					isImportant,
					repeatType,
					repeatDaysOfWeek: repeatType === 'WEEKLY' ? repeatDaysOfWeek : undefined,
					repeatDaysOfMonth:
						repeatType === 'MONTHLY' ? repeatDaysOfMonth : undefined,
					excludeHoliday: excludeHolidays,
					// category,
					// isPublic: isPublic === '공개',
					// memo: memo.trim() || undefined,
				}),
			)
		} else {
			const endDateTime = timeEnabled
				? `${date}T${time}:00`
				: `${date}T23:59:59`
			// 화면에 없는 값(알림)은 기존 값을 그대로 보낸다
			save(
				toScheduleUpdate(item, {
					title: title.trim(),
					endDateTime,
					isAllDay: !timeEnabled,
					isImportant,
					// category,
					// isPublic: isPublic === '공개',
					// memo: memo.trim() || undefined,
				}),
			)
		}
	}

	return (
		<div className="flex flex-col gap-4">
			{/* 헤더 */}
			<div className="flex items-center justify-between">
				<span className="font-semibold text-pont-01">
					{isRoutine ? '루틴 수정' : '할 일 수정'}
				</span>
				<button
					type="button"
					onClick={onCancel}
					className="flex h-7 w-7 items-center justify-center rounded-full text-pont-02 hover:bg-back-02"
					aria-label="닫기"
				>
					<X size={16} />
				</button>
			</div>

			{/* 제목 */}
			<input
				type="text"
				value={title}
				onChange={(e) => setTitle(e.target.value)}
				placeholder="일정 입력"
				className="border-b border-pont-02 pb-2 text-lg font-medium text-pont-01 outline-none placeholder:text-pont-grey focus:border-pont-01"
				onKeyDown={(e) => {
					if (e.key === 'Enter') handleSave()
				}}
				// biome-ignore lint/a11y/noAutofocus: 모달 오픈 시 제목 입력 포커스 의도
				autoFocus
			/>

			{/* 중요 (Figma: 따로 떨어진 카드) */}
			<FormCard>
				<FormRow icon={Star} label="중요" last>
					<Checkbox
						checked={isImportant}
						onChange={() => setIsImportant((v) => !v)}
						aria-label="중요"
					/>
				</FormRow>
			</FormCard>

			{/* 필드 */}
			<FormCard>
				{isRoutine ? (
					<>
						{/* 반복: Figma 셀렉트. 루틴 수정이라 '없음'(할 일로 바꾸기)은 빼고 매일·매주·매월만 */}
						<FormRow
							icon={Repeat}
							label="반복"
							last={repeatType === 'DAILY'}
						>
							<DropdownSelect
								options={REPEAT_LABELS}
								value={REPEAT_LABEL[repeatType]}
								onChange={(label) => setRepeatType(labelToRepeatType(label))}
							/>
						</FormRow>

						{/* 요일 선택 (매주) */}
						{repeatType === 'WEEKLY' && (
							<div className="py-3">
								<WeekdayPicker value={repeatDaysOfWeek} onToggle={toggleDay} />
							</div>
						)}

						{/* 날짜 선택 (매월) */}
						{repeatType === 'MONTHLY' && (
							<div className="py-3">
								<MonthDayPicker value={repeatDaysOfMonth} onToggle={toggleDate} />
							</div>
						)}
					</>
				) : (
					<>
						<FormRow icon={CalendarDays} label="날짜" last={openPicker === 'date'}>
							<button
								type="button"
								onClick={() => togglePicker('date')}
								className="text-sm text-pont-01 hover:opacity-70"
							>
								{formatDateLabel(date)}
							</button>
						</FormRow>
						{openPicker === 'date' && (
							<MiniCalendar
								value={date}
								onSelect={(d) => {
									setDate(d)
									setOpenPicker(null)
								}}
								className="border-b border-stroke-01 pb-3"
							/>
						)}

						{/* 카테고리·공개 상태가 빠지면서 마지막 행 */}
						<FormRow
							icon={Clock}
							label="시간"
							last={!(timeEnabled && openPicker === 'time')}
						>
							<div className="flex items-center gap-3">
								{timeEnabled && (
									<button
										type="button"
										onClick={() => togglePicker('time')}
										className="text-sm tabular-nums text-pont-02 hover:opacity-70"
									>
										{formatTimeLabel(time)}
									</button>
								)}
								<ToggleSwitch
									checked={timeEnabled}
									aria-label="시간 설정"
									onChange={() => {
										// 켜면 시간 휠을 바로 펼친다 (Figma)
										setOpenPicker(timeEnabled ? null : 'time')
										setTimeEnabled((v) => !v)
									}}
								/>
							</div>
						</FormRow>
						{timeEnabled && openPicker === 'time' && (
							<TimeWheelPicker value={time} onChange={setTime} className="py-3" />
						)}

						{/* 카테고리·공개 상태는 API에서 제거됨
						<FormRow label="카테고리">
							<DropdownSelect
								options={CATEGORY_LABELS}
								value={categoryToLabel(category)}
								onChange={(label) => setCategory(labelToCategory(label))}
							/>
						</FormRow>

						<FormRow label="공개 상태" last>
							<DropdownSelect
								options={PUBLIC_OPTIONS}
								value={isPublic}
								onChange={setIsPublic}
							/>
						</FormRow>
						*/}
					</>
				)}
			</FormCard>

			{/* 공휴일 제외: Figma 시안에는 없지만 서버 값이라 유지 */}
			{isRoutine && (
				<div className="flex items-center gap-2 px-1">
					<Checkbox
						checked={excludeHolidays}
						onChange={() => setExcludeHolidays((v) => !v)}
						aria-label="공휴일 제외"
					/>
					<span className="text-sm text-pont-02">공휴일 제외</span>
				</div>
			)}

			{/* 카테고리·공개 상태는 API에서 제거됨 (루틴)
			<FormRow label="카테고리">
				<DropdownSelect
					options={CATEGORY_LABELS}
					value={categoryToLabel(category)}
					onChange={(label) => setCategory(labelToCategory(label))}
				/>
			</FormRow>

			<FormRow label="공개 상태" last>
				<DropdownSelect
					options={PUBLIC_OPTIONS}
					value={isPublic}
					onChange={setIsPublic}
				/>
			</FormRow>
			*/}

			{/* todo: 알림 행(없음·10분 전·30분 전·1시간 전) — 웹 알림 적용 여부 결정 후 추가 (model/update.ts toNotificationType 참고) */}

			{/* 메모는 API에서 제거됨
			<textarea
				value={memo}
				onChange={(e) => setMemo(e.target.value)}
				placeholder="메모"
				rows={3}
				className="resize-none rounded-xl bg-gray-50 p-3 text-sm text-gray-700 outline-none placeholder:text-gray-300 focus:ring-1 focus:ring-[#B286FD]"
			/>
			*/}

			{/* 버튼 */}
			<div className="flex gap-2">
				<button
					type="button"
					onClick={onCancel}
					className="flex-1 rounded-md border border-stroke-01 py-3 text-sm font-medium text-pont-01 transition-colors hover:bg-back-01"
				>
					취소
				</button>
				<button
					type="button"
					onClick={handleSave}
					disabled={isPending || !title.trim()}
					className="flex-1 rounded-md bg-key-01 py-3 text-sm font-semibold text-white transition-colors hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey"
				>
					{isPending ? '저장 중...' : '수정하기'}
				</button>
			</div>
		</div>
	)
}

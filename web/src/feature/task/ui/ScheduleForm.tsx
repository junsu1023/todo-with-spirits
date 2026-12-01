import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { CalendarDays, Clock, Star, X } from 'lucide-react'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { createTask } from '@/feature/task/api/mutate'
import { MiniCalendar } from '@/shared/ui/mini-calendar'
import { Popover, PopoverContent, PopoverTrigger } from '@/shared/ui/popover'
import { TimeWheelPicker } from '@/shared/ui/time-wheel-picker'
import { ToggleSwitch } from '@/shared/ui/toggle-switch'
import {
	type ScheduleFormValues,
	scheduleSchema,
} from '../model/scheduleSchema'
import {
	FormRow,
	formatDateLabel,
	formatTimeLabel,
} from './TaskFormParts'

// 토글은 shared/ui/toggle-switch로 옮김 (디자인 리뉴얼)

function formatDateBadge(date: string, time?: string) {
	const d = new Date(date)
	const label = `${d.getMonth() + 1}.${d.getDate()}`
	return time ? `${label} ${time}` : label
}

interface ScheduleFormProps {
	dateStr: string
}

function nowTimeStr() {
	const d = new Date()
	return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

export function ScheduleForm({ dateStr }: ScheduleFormProps) {
	const queryClient = useQueryClient()

	const { register, handleSubmit, setValue, watch, reset } =
		useForm<ScheduleFormValues>({
			resolver: zodResolver(scheduleSchema),
			defaultValues: {
				title: '',
				endDate: '',
				isAllDay: true,
				endTime: nowTimeStr(),
				isImportant: false,
			},
		})

	const { mutate, isPending } = useMutation({
		mutationFn: createTask,
		onSuccess: (res) => {
			if (res.result !== 'success') return
			queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
			reset()
		},
	})

	const endDate = watch('endDate')
	const isAllDay = watch('isAllDay')
	const isImportant = watch('isImportant')
	const endTime = watch('endTime')

	const hasDate = endDate !== ''
	// 팝오버 안에서 펼친 날짜 달력·시간 휠 (Figma: 행을 누르면 아래로 펼쳐진다)
	const [openPicker, setOpenPicker] = useState<'date' | 'time' | null>(null)
	const togglePicker = (picker: 'date' | 'time') =>
		setOpenPicker((prev) => (prev === picker ? null : picker))

	const onSubmit = (values: ScheduleFormValues) => {
		const resolvedDate = values.endDate || dateStr
		const endDateTime = values.isAllDay
			? `${resolvedDate}T23:59:59`
			: // 날짜 뱃지를 지우면 endTime이 ''이 되어 ??로는 걸러지지 않는다
				`${resolvedDate}T${values.endTime || '00:00'}`

		mutate({
			title: values.title,
			isAllDay: values.isAllDay,
			// 시작일시는 API에서 제거됨 (endDateTime 날짜로 저장)
			// startDatetime: `${resolvedDate}T00:00:00`,
			endDateTime,
			isImportant: values.isImportant,
			// NONE = 할 일 (서버 할 일·루틴 API 통합)
			repeatType: 'NONE',
		})
	}

	return (
		<form
			onSubmit={handleSubmit(onSubmit)}
			className="flex items-center gap-2 rounded-md border border-stroke-01 bg-white px-4 py-3"
		>
			<input
				type="text"
				placeholder="새로운 할 일을 입력하세요..."
				{...register('title')}
				className="flex-1 bg-transparent text-sm text-pont-01 outline-none placeholder:text-pont-grey"
			/>

			{/* 날짜 뱃지 */}
			{hasDate && (
				<span className="flex shrink-0 items-center gap-1 rounded-full bg-back-02 px-2.5 py-1 text-xs text-pont-01">
					{formatDateBadge(endDate, !isAllDay ? endTime : undefined)}
					<button
						type="button"
						onClick={() => {
							setValue('endDate', '')
							setValue('endTime', '')
							setValue('isAllDay', true)
						}}
						className="hover:opacity-60"
						aria-label="날짜 지우기"
					>
						<X size={10} />
					</button>
				</span>
			)}

			{/* 날짜/시간 Popover: 기본 date·time 입력 대신 Figma 달력·시간 휠 */}
			<Popover onOpenChange={(open) => !open && setOpenPicker(null)}>
				<PopoverTrigger
					className="shrink-0 hover:opacity-70"
					aria-label="날짜 및 시간 설정"
				>
					<Clock
						size={17}
						className={hasDate ? 'text-pont-01' : 'text-pont-grey'}
					/>
				</PopoverTrigger>
				<PopoverContent
					side="top"
					align="end"
					className="w-80 gap-0 bg-white px-3 py-0 ring-stroke-01"
				>
					<FormRow icon={CalendarDays} label="날짜">
						<button
							type="button"
							onClick={() => togglePicker('date')}
							className="text-sm text-pont-01 hover:opacity-70"
						>
							{formatDateLabel(endDate || dateStr)}
						</button>
					</FormRow>
					{openPicker === 'date' && (
						<MiniCalendar
							value={endDate || dateStr}
							onSelect={(d) => {
								setValue('endDate', d)
								setOpenPicker(null)
							}}
							className="border-b border-stroke-01 py-3"
						/>
					)}
					<FormRow icon={Clock} label="시간" last>
						<div className="flex items-center gap-3">
							{!isAllDay && (
								<button
									type="button"
									onClick={() => togglePicker('time')}
									className="text-sm tabular-nums text-pont-02 hover:opacity-70"
								>
									{formatTimeLabel(endTime || nowTimeStr())}
								</button>
							)}
							<ToggleSwitch
								checked={!isAllDay}
								aria-label="시간 설정"
								onChange={() => {
									// 켜면 날짜를 정하고(없으면 보고 있는 날짜) 시간 휠을 바로 펼친다 (Figma)
									if (isAllDay) {
										if (!endDate) setValue('endDate', dateStr)
										if (!endTime) setValue('endTime', nowTimeStr())
										setOpenPicker('time')
									} else {
										setOpenPicker(null)
									}
									setValue('isAllDay', !isAllDay)
								}}
							/>
						</div>
					</FormRow>
					{!isAllDay && openPicker === 'time' && (
						<TimeWheelPicker
							value={endTime || nowTimeStr()}
							onChange={(t) => setValue('endTime', t)}
							className="border-t border-stroke-01 py-3"
						/>
					)}
				</PopoverContent>
			</Popover>

			{/* 중요 표시 */}
			<button
				type="button"
				onClick={() => setValue('isImportant', !isImportant)}
				className="shrink-0"
				aria-label={isImportant ? '중요 해제' : '중요 표시'}
			>
				<Star
					size={18}
					className={
						isImportant
							? 'fill-key-02-b text-key-02-b'
							: 'text-pont-grey hover:text-pont-02'
					}
				/>
			</button>

			<button
				type="submit"
				disabled={isPending}
				className="shrink-0 rounded-md bg-key-01 px-4 py-1.5 text-sm font-medium text-white transition-colors hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey"
			>
				추가
			</button>
		</form>
	)
}

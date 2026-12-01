import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Repeat, Star } from 'lucide-react'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { createTask } from '@/feature/task/api/mutate'
import { DropdownSelect } from '@/shared/ui/dropdown-select'
import { type RoutineFormValues, routineSchema } from '../model/routineSchema'
import type { DayOfWeek } from '../model/type'
import {
	FormRow,
	labelToRepeatType,
	MonthDayPicker,
	REPEAT_LABEL,
	REPEAT_LABELS,
	WeekdayPicker,
} from './TaskFormParts'

export function RoutineForm() {
	const queryClient = useQueryClient()

	const {
		register,
		handleSubmit,
		setValue,
		watch,
		reset,
		formState: { errors },
	} = useForm<RoutineFormValues>({
		resolver: zodResolver(routineSchema),
		defaultValues: {
			title: '',
			repeatType: 'DAILY',
			repeatDaysOfWeek: [],
			repeatDaysOfMonth: [],
		},
	})

	const { mutate, isPending } = useMutation({
		mutationFn: createTask,
		onSuccess: (res) => {
			if (res.result !== 'success') return
			queryClient.invalidateQueries({ queryKey: ['task', 'calendar'] })
			reset()
			setIsImportant(false)
		},
	})

	// 중요 표시 (Figma 일정 추가에는 할 일·루틴 모두 '중요'가 있다. 서버 TaskRequest.isImportant)
	const [isImportant, setIsImportant] = useState(false)

	const repeatType = watch('repeatType')
	const repeatDaysOfWeek = watch('repeatDaysOfWeek')
	const repeatDaysOfMonth = watch('repeatDaysOfMonth')

	const toggleDay = (day: DayOfWeek) => {
		const next = repeatDaysOfWeek.includes(day)
			? repeatDaysOfWeek.filter((d) => d !== day)
			: [...repeatDaysOfWeek, day]
		setValue('repeatDaysOfWeek', next, { shouldValidate: true })
	}

	const toggleDate = (date: number) => {
		const next = repeatDaysOfMonth.includes(date)
			? repeatDaysOfMonth.filter((d) => d !== date)
			: [...repeatDaysOfMonth, date]
		setValue('repeatDaysOfMonth', next, { shouldValidate: true })
	}

	const onSubmit = (values: RoutineFormValues) => {
		mutate({
			title: values.title,
			isImportant,
			repeatType: values.repeatType,
			...(values.repeatDaysOfWeek.length > 0 && {
				repeatDaysOfWeek: values.repeatDaysOfWeek,
			}),
			...(values.repeatDaysOfMonth.length > 0 && {
				repeatDaysOfMonth: values.repeatDaysOfMonth,
			}),
			...(values.repeatEndDate && { repeatEndDate: values.repeatEndDate }),
			// 메모는 API에서 제거됨
			// ...(values.memo && { memo: values.memo }),
		})
	}

	return (
		<form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-3">
			{/* 제목 입력 */}
			<div className="flex items-center gap-2 rounded-md border border-stroke-01 bg-white px-4 py-3">
				<input
					type="text"
					placeholder="루틴 이름을 입력하세요..."
					{...register('title')}
					className="flex-1 bg-transparent text-sm text-pont-01 outline-none placeholder:text-pont-grey"
				/>
				<button
					type="button"
					onClick={() => setIsImportant((v) => !v)}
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
			</div>
			{errors.title && (
				<p className="px-1 text-xs text-sub-02">{errors.title.message}</p>
			)}

			{/* 반복 설정: 버튼 묶음 대신 Figma 셀렉트 (루틴 탭이라 '없음'은 뺀다) */}
			<div className="flex flex-col rounded-md border border-stroke-01 bg-white px-3">
				<FormRow icon={Repeat} label="반복" last={repeatType === 'DAILY'}>
					<DropdownSelect
						options={REPEAT_LABELS}
						value={REPEAT_LABEL[repeatType]}
						onChange={(label) =>
							setValue('repeatType', labelToRepeatType(label), {
								shouldValidate: true,
							})
						}
					/>
				</FormRow>

				{repeatType === 'WEEKLY' && (
					<div className="flex flex-col gap-2 py-3">
						<WeekdayPicker value={repeatDaysOfWeek} onToggle={toggleDay} />
						{errors.repeatDaysOfWeek && (
							<p className="text-xs text-sub-02">요일을 선택해주세요</p>
						)}
					</div>
				)}

				{repeatType === 'MONTHLY' && (
					<div className="flex flex-col gap-2 py-3">
						<MonthDayPicker value={repeatDaysOfMonth} onToggle={toggleDate} />
						{errors.repeatDaysOfMonth && (
							<p className="text-xs text-sub-02">날짜를 선택해주세요</p>
						)}
					</div>
				)}
			</div>
		</form>
	)
}

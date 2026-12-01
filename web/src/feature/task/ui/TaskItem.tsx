import { Accordion } from '@base-ui/react/accordion'
import { CalendarClock, Pencil, Trash2 } from 'lucide-react'
import type { ReactNode } from 'react'

interface TaskItemProps {
	value: string
	title: string
	isCompleted: boolean
	// 디자인 리뉴얼: 완료 체크는 할 일·루틴 모두 pont-01 (Figma). 이전 checkColor(#48CAD9·#B2F042)는 사용 안 함
	// checkColor: string
	onToggle: () => void
	onPostpone: () => void
	onEdit: () => void
	onDelete: () => void
	subtitle?: ReactNode
	trailing?: ReactNode
}

function CheckButton({
	checked,
	onToggle,
}: {
	checked: boolean
	onToggle: () => void
}) {
	return (
		<button
			type="button"
			onClick={onToggle}
			aria-label={checked ? '완료 취소' : '완료'}
			className={`flex size-6 shrink-0 items-center justify-center rounded-full transition-colors ${
				checked ? 'bg-pont-01' : 'border-[1.5px] border-pont-grey bg-white'
			}`}
		>
			{checked && (
				<svg
					viewBox="0 0 24 24"
					className="size-[13px] fill-none stroke-white stroke-[3]"
					role="img"
					aria-label="완료"
				>
					<polyline points="20 6 9 17 4 12" />
				</svg>
			)}
		</button>
	)
}

export function TaskItem({
	value,
	title,
	isCompleted,
	onToggle,
	onPostpone,
	onEdit,
	onDelete,
	subtitle,
	trailing,
}: TaskItemProps) {
	return (
		<Accordion.Item
			value={value}
			// ring(바깥 그림자)은 스크롤 목록 끝에서 잘려서 안쪽에 그려지는 border를 쓴다
			className="flex cursor-pointer flex-col rounded-md border border-transparent p-1.5 transition-colors hover:bg-back-01 data-[open]:border-stroke-01 data-[open]:bg-back-01"
		>
			<div className="flex items-center gap-3">
				<CheckButton checked={isCompleted} onToggle={onToggle} />
				<Accordion.Header render={<div />} className="flex min-w-0 flex-1">
					<Accordion.Trigger className="flex w-full flex-col text-left">
						<span
							className={`text-base ${
								isCompleted ? 'text-pont-grey line-through' : 'text-pont-01'
							}`}
						>
							{title}
						</span>
						{subtitle}
					</Accordion.Trigger>
				</Accordion.Header>
				{trailing}
			</div>
			<Accordion.Panel className="ml-9 mt-1.5 flex items-center gap-1">
				{/* todo: 핸들러 연결 필요 */}
				<button
					type="button"
					onClick={onPostpone}
					className="flex items-center gap-1 rounded-lg px-2 py-1 text-xs text-pont-02 transition-colors hover:bg-back-02 hover:text-pont-01"
				>
					<CalendarClock size={13} />
					미루기
				</button>
				<button
					type="button"
					onClick={onEdit}
					className="flex items-center gap-1 rounded-lg px-2 py-1 text-xs text-pont-02 transition-colors hover:bg-back-02 hover:text-pont-01"
				>
					<Pencil size={13} />
					수정
				</button>
				<button
					type="button"
					onClick={onDelete}
					className="flex items-center gap-1 rounded-lg px-2 py-1 text-xs text-sub-02 transition-colors hover:bg-key-02-op"
				>
					<Trash2 size={13} />
					삭제
				</button>
			</Accordion.Panel>
		</Accordion.Item>
	)
}

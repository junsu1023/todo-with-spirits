import { useState } from 'react'
import { RoutineForm } from './RoutineForm'
import { ScheduleForm } from './ScheduleForm'

type InputTab = '할 일' | '루틴'
const INPUT_TABS: InputTab[] = ['할 일', '루틴']

interface TaskInputDockProps {
	dateStr: string
}

export function TaskInputDock({ dateStr }: TaskInputDockProps) {
	const [inputTab, setInputTab] = useState<InputTab>('할 일')

	return (
		<div className="flex flex-col gap-3 rounded-md bg-back-02 p-4">
			<div className="flex gap-2">
				{INPUT_TABS.map((tab) => (
					<button
						key={tab}
						type="button"
						onClick={() => setInputTab(tab)}
						className={`rounded-full px-4 py-1.5 text-sm font-medium transition-colors ${
							inputTab === tab
								? 'bg-key-01 text-white'
								: 'border border-stroke-01 bg-white text-pont-02 hover:text-pont-01'
						}`}
					>
						{tab}
					</button>
				))}
			</div>

			{inputTab === '할 일' ? (
				<ScheduleForm dateStr={dateStr} />
			) : (
				<RoutineForm />
			)}
		</div>
	)
}

import { Card } from './card'

export function StatCard({
	label,
	value,
	unit,
}: {
	label: string
	value: number
	unit: string
}) {
	return (
		<Card className="flex w-full flex-col items-center justify-center gap-2 p-4 ring-stroke-01">
			<span className="text-sm text-pont-02">{label}</span>
			<div className="flex items-end gap-1">
				<span className="text-5xl font-bold text-pont-01">{value}</span>
				<span className="mb-1 text-lg font-medium text-pont-02">{unit}</span>
			</div>
		</Card>
	)
}

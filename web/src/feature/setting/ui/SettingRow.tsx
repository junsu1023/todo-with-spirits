import { ChevronRight, type LucideIcon } from 'lucide-react'
import { Link } from 'react-router-dom'

const BASE_CLASS =
	'flex w-full items-center gap-4 rounded-md border border-stroke-01 bg-white px-5 py-4 text-left transition-colors hover:bg-back-01'

export function SettingRow({
	icon: Icon,
	label,
	description,
	href,
}: {
	icon: LucideIcon
	label: string
	description: string
	href?: string
}) {
	const inner = (
		<>
			<div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-back-02">
				<Icon size={16} className="text-pont-02" />
			</div>
			<div className="flex flex-1 flex-col gap-0.5">
				<span className="text-sm font-medium text-pont-01">{label}</span>
				<span className="text-xs text-pont-02">{description}</span>
			</div>
			<ChevronRight size={16} className="shrink-0 text-pont-grey" />
		</>
	)

	if (href) {
		return (
			<Link to={href} className={BASE_CLASS}>
				{inner}
			</Link>
		)
	}

	return (
		<button type="button" className={BASE_CLASS}>
			{inner}
		</button>
	)
}

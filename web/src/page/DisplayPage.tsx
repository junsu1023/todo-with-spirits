import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { updateDisplaySetting } from '@/feature/setting/api/mutate'
import { getDisplaySetting } from '@/feature/setting/api/query'
import {
	LANGUAGE_LABELS,
	LANGUAGE_OPTIONS,
	labelToLanguage,
} from '@/feature/setting/model/constants'
import type { DisplaySetting } from '@/feature/setting/model/type'
import { DropdownSelect } from '@/shared/ui/dropdown-select'
import { ToggleSwitch } from '@/shared/ui/toggle-switch'

const TOGGLE_ROWS: {
	key: keyof Pick<DisplaySetting, 'darkMode' | 'ddayDisplayEnabled'>
	label: string
}[] = [
	{ key: 'darkMode', label: '다크모드' },
	{ key: 'ddayDisplayEnabled', label: '플랜 디데이 표시' },
]

export function DisplayPage() {
	const queryClient = useQueryClient()

	const { data: settingData } = useQuery({
		queryKey: ['setting', 'display'],
		queryFn: getDisplaySetting,
	})
	const setting = settingData?.result === 'success' ? settingData.detail : null

	const { mutate } = useMutation({
		mutationFn: updateDisplaySetting,
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['setting', 'display'] })
			}
		},
	})

	return (
		<div className="flex max-w-lg flex-1 flex-col gap-1 overflow-y-auto">
			{TOGGLE_ROWS.map(({ key, label }) => (
				<div
					key={key}
					className="flex items-center justify-between rounded-md border border-stroke-01 bg-white px-5 py-3"
				>
					<span className="text-sm text-pont-01">{label}</span>
					{/* 디자인 리뉴얼: 공용 토글(켜짐 pont-01)로 교체 (이전: base-ui Switch + #B286FD) */}
					<ToggleSwitch
						checked={setting?.[key] ?? false}
						aria-label={label}
						onChange={() => mutate({ [key]: !(setting?.[key] ?? false) })}
					/>
				</div>
			))}

			{/* 아직 서비스 적용은 안됌 */}
			<div className="flex items-center justify-between rounded-md border border-stroke-01 bg-white px-5 py-3">
				<span className="text-sm text-pont-01">언어</span>
				<DropdownSelect
					options={LANGUAGE_OPTIONS}
					value={LANGUAGE_LABELS[setting?.language ?? 'system']}
					onChange={(label) => mutate({ language: labelToLanguage(label) })}
				/>
			</div>
		</div>
	)
}

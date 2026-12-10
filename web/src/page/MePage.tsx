import { useQuery } from '@tanstack/react-query'
import { Lock } from 'lucide-react'
import { Link } from 'react-router-dom'
import { getCurrentSpirit } from '@/entity/spirit'
import { SETTING_ITEMS, SettingRow } from '@/feature/setting'
import { SpiritListModal } from '@/feature/spirit'
import { getMe } from '@/feature/user/api/query'
import sampleSpiritImage from '@/shared/assets/sample-spirit.png'
import {
	FOREST_COMING_SOON_MESSAGE,
	notifyComingSoon,
} from '@/shared/lib/comingSoon'
import { ROUTES } from '@/shared/routes'
import { Avatar, AvatarFallback, AvatarImage } from '@/shared/ui/avatar'
import { Card } from '@/shared/ui/card'
import { StatCard } from '@/shared/ui/StatCard'

const MOCK_STATS = {
	streak: 12,
	totalCompleted: 48,
}

// ─── Page ─────────────────────────────────────────────────────────────────────

export function MePage() {
	const { data: meData } = useQuery({
		queryKey: ['user', 'me'],
		queryFn: getMe,
	})
	const me = meData?.result === 'success' ? meData.detail : null

	const { data: spiritData } = useQuery({
		queryKey: ['spirit', 'current'],
		queryFn: getCurrentSpirit,
	})

	const spirit =
		spiritData?.result === 'success' ? spiritData.detail : undefined

	return (
		<main className="flex h-screen flex-col overflow-hidden bg-back-01 p-6">
			<div className="flex flex-col gap-5">
				{/* 상단 3열 카드 */}
				<div className="flex gap-4">
					<Card className="flex w-65 shrink-0 flex-col items-center gap-3 p-6 ring-stroke-01">
						<Avatar className="size-16">
							<AvatarImage src="" alt="profile" />
							<AvatarFallback className="bg-back-02 text-lg text-pont-01">
								{me?.nickname?.[0]?.toUpperCase() ?? 'U'}
							</AvatarFallback>
						</Avatar>
						<div className="flex flex-col items-center gap-1">
							<div className="flex items-center gap-1.5">
								<span className="text-base font-semibold text-pont-01">
									{me?.nickname ?? '-'}
								</span>
								{me?.role === 'ADMIN' && (
									<span className="rounded-full bg-key-02-op px-2 py-0.5 text-xs font-semibold text-key-02-b">
										관리자
									</span>
								)}
							</div>
							<div className="flex items-center gap-1.5">
								<span className="text-xs text-pont-02">
									{me?.email ??
										(me?.loginType === 'SOCIAL' ? '이메일 없음' : '-')}
								</span>
								{me?.email && me.emailVerificationStatus === 'VERIFIED' && (
									<span className="rounded-full bg-key-01-op px-1.5 py-0.5 text-xs font-medium text-key-01-b">
										인증
									</span>
								)}
								{me?.email && me.emailVerificationStatus !== 'VERIFIED' && (
									<span className="rounded-full bg-key-02-op px-1.5 py-0.5 text-xs font-medium text-sub-02">
										미인증
									</span>
								)}
							</div>
						</div>
						<Link
							to={ROUTES.MYPAGE_SETTING_ACCOUNT}
							className="rounded-full bg-back-02 px-4 py-1.5 text-xs font-medium text-pont-01 transition-colors hover:bg-stroke-01"
						>
							계정 관리
						</Link>
					</Card>

					<StatCard label="연속 달성" value={MOCK_STATS.streak} unit="일" />
					<StatCard
						label="총 완료 수"
						value={MOCK_STATS.totalCompleted}
						unit="개"
					/>
				</div>

				{/* 내 정령 */}
				<Card className="flex flex-col gap-4 p-6 ring-stroke-01">
					<div className="flex items-center justify-between">
						<span className="text-base font-bold text-pont-01">내 정령</span>
						<span className="rounded-full bg-key-01-op px-3 py-1 text-xs font-medium text-key-01-b">
							대표 정령
						</span>
					</div>

					<div className="flex items-center gap-5">
						{/* 서버 응답이 imageUrl → image.url로 바뀜 (웹용 에셋이 없으면 null → 기본 이미지) */}
						<img
							src={spirit?.image?.url || sampleSpiritImage}
							alt={spirit?.spiritName ?? '정령'}
							className="h-24 w-24 shrink-0 rounded-md border border-stroke-01 bg-white object-contain"
							onError={(e) => {
								e.currentTarget.src = sampleSpiritImage
							}}
						/>

						<div className="flex flex-1 flex-col gap-2">
							<div className="flex items-center justify-between">
								<div className="flex items-center gap-2">
									<span className="text-lg font-bold text-pont-01">
										{spirit?.spiritName ?? '—'}
									</span>
									{/* 정령 단계(stage)가 서버 응답에서 제거됨
									<span className="flex h-5 w-5 items-center justify-center rounded-full bg-[#B286FD] text-xs font-bold text-white">
										{spirit?.stage ?? '—'}
									</span>
									*/}
								</div>
								{/* 서버 exp가 상한 없는 누적값이 되어 %·진행 바 대신 아래 누적 숫자만 보여준다
								<span className="text-2xl font-bold text-[#B286FD]">
									{spirit?.exp ?? 0}%
								</span>
								*/}
							</div>

							<span className="text-xs text-pont-02">
								EXP {spirit?.exp ?? 0}
							</span>

							{/*
							<div className="h-2 w-full overflow-hidden rounded-full bg-gray-100">
								<div
									className="h-full rounded-full bg-[#B286FD] transition-all"
									style={{ width: `${spirit?.exp ?? 0}%` }}
								/>
							</div>
							*/}

							<div className="mt-1 flex gap-2">
								{/* 숲(정령 보기)은 아직 준비 중: 이동하지 않고 안내만 띄운다
								    todo: 숲이 준비되면 <Link to={ROUTES.FOREST}>로 되돌리기 */}
								<button
									type="button"
									onClick={() => notifyComingSoon('forest', FOREST_COMING_SOON_MESSAGE)}
									aria-label="정령 보기 (준비 중)"
									className="flex flex-1 items-center justify-center gap-1.5 rounded-md border border-stroke-01 bg-back-01 py-2 text-sm font-medium text-pont-grey transition-colors hover:text-pont-02"
								>
									<Lock size={14} />
									정령 보기
								</button>
								<SpiritListModal representativeId={spirit?.id ?? 0} />
							</div>
						</div>
					</div>
				</Card>

				{/* 설정 목록 */}
				<div className="flex flex-col gap-2">
					{SETTING_ITEMS.map((item) => (
						<SettingRow
							key={item.label}
							icon={item.icon}
							label={item.label}
							description={item.description}
							href={item.href}
						/>
					))}
				</div>
			</div>
		</main>
	)
}

export default MePage

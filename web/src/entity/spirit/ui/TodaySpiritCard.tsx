import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
// 오늘의 성장 포인트가 빠지면서 사용 안 함
// import { Flame } from 'lucide-react'
import { getCurrentSpirit } from '@/entity/spirit'
import { cn } from '@/lib/utils'
import sampleSpiritImage from '@/shared/assets/sample-spirit.png'
import { Card } from '@/shared/ui/card'
import { Skeleton } from '@/shared/ui/skeleton'
import { useSpeechLine } from '../model/speechLine'
import { SpeechBubble } from './SpeechBubble'

// 정령을 누를 때 무작위로 재생하는 애니메이션 (index.css의 spirit-bounce·spirit-tilt)
// motion-safe: 사용자가 '동작 줄이기'를 켜 두면 재생하지 않는다
const SPIRIT_ANIMATIONS = [
	'motion-safe:animate-spirit-bounce',
	'motion-safe:animate-spirit-tilt',
]
const pickAnimation = () =>
	SPIRIT_ANIMATIONS[Math.floor(Math.random() * SPIRIT_ANIMATIONS.length)]

function TodaySpiritCardSkeleton() {
	return (
		<Card className="flex flex-col items-center gap-4 p-6">
			<Skeleton className="h-[120px] w-[120px] rounded-xl" />
			<div className="flex w-full flex-col gap-3">
				<div className="flex flex-col gap-1.5">
					<Skeleton className="h-5 w-4/5 rounded" />
					<Skeleton className="h-5 w-3/5 rounded" />
				</div>
				<div className="flex flex-col gap-2">
					<Skeleton className="h-4 w-24 rounded" />
					<Skeleton className="h-1 w-full rounded-full" />
					<Skeleton className="h-8 w-full rounded-md" />
				</div>
			</div>
		</Card>
	)
}

export function TodaySpiritCard() {
	const { data, isPending } = useQuery({
		queryKey: ['spirit', 'current'],
		queryFn: getCurrentSpirit,
	})

	const spirit = data?.result === 'success' ? data.detail : null
	// 말풍선 대사·하트는 화면에 들어올 때 뽑고, 정령을 누르면 다시 뽑는다 (훅이라 로딩 화면보다 먼저 부른다)
	const speech = useSpeechLine(spirit?.spiritName ?? '정령')
	// 재생할 애니메이션과, 같은 애니메이션도 다시 재생되도록 바꿔 주는 key
	const [motion, setMotion] = useState(() => ({
		key: 0,
		className: pickAnimation(),
	}))

	const handleSpiritClick = () => {
		speech.reroll()
		setMotion((prev) => ({ key: prev.key + 1, className: pickAnimation() }))
	}

	if (isPending) return <TodaySpiritCardSkeleton />

	// 특성별 경험치(focusExp 등)가 서버 응답에서 제거됨
	// todo: 오늘의 성장 포인트를 보여줄 값이 정해지면 다시 연결
	// const todayPoints = spirit
	// 	? (spirit.focusExp ?? 0) +
	// 		(spirit.vitalityExp ?? 0) +
	// 		(spirit.consistencyExp ?? 0) +
	// 		(spirit.creativityExp ?? 0)
	// 	: 0

	return (
		<Card className="flex flex-col items-center gap-4 p-6 ring-stroke-01">
			{/* 정령 + 말풍선
			    말풍선은 absolute로 띄우지 않고 정령 위에 쌓는다. 카드가 overflow-hidden이라
			    대사가 길어지면 absolute 말풍선은 카드 밖으로 잘린다. 꼬리·하트만 말풍선 안에서 absolute */}
			<div className="flex w-full flex-col items-center gap-3">
				{/* key가 바뀌면 말풍선이 새로 그려지며 살짝 커지면서 나타난다 */}
				<SpeechBubble
					key={speech.key}
					text={speech.text}
					isLike={speech.isLike}
					className="motion-safe:animate-in motion-safe:fade-in motion-safe:zoom-in-95"
				/>
				{/* 정령을 누르면 대사를 다시 뽑고, 통통 뛰기·갸웃갸웃 중 하나를 재생한다 */}
				<button
					type="button"
					onClick={handleSpiritClick}
					aria-label={`${spirit?.spiritName ?? '정령'}에게 말 걸기`}
					className="rounded-xl outline-none focus-visible:ring-2 focus-visible:ring-pont-02"
				>
					{/* 서버 응답이 imageUrl → image.url로 바뀜 (웹용 에셋이 없으면 null → 기본 이미지) */}
					<img
						key={motion.key}
						src={spirit?.image?.url || sampleSpiritImage}
						alt=""
						className={cn(
							'h-[120px] w-[120px] origin-bottom rounded-xl object-cover',
							motion.className,
						)}
						onError={(e) => {
							e.currentTarget.src = sampleSpiritImage
						}}
					/>
				</button>
			</div>
			<div className="flex w-full flex-col gap-3">
				{/* 이전 응원 메시지 → 위 말풍선으로 대체
				<span className="text-lg font-bold leading-snug text-pont-01">
					벌써 절반 왔어요!
					<br />
					{spirit?.spiritName ?? '—'}랑 조금 더 힘내봐요
				</span>
				*/}

				<div className="flex flex-col gap-2">
					{/* 이름 + 레벨 + EXP 수치 */}
					<div className="flex items-center justify-between">
						<div className="flex items-center gap-1.5">
							<span className="text-sm font-semibold text-pont-01">
								{spirit?.spiritName ?? '—'}
							</span>
							{/* 정령 단계(stage)가 서버 응답에서 제거됨
							<span className="flex h-4 w-4 items-center justify-center rounded-full bg-[#B286FD] text-[10px] font-bold text-white">
								{spirit?.stage ?? 1}
							</span>
							*/}
						</div>
						{/* 서버 exp는 상한 없는 누적값이라 / 100 대신 누적 숫자만 보여준다 */}
						<span className="text-xs text-pont-02">
							EXP {spirit?.exp ?? 0}
						</span>
					</div>

					{/* EXP 바: 서버 exp가 상한 없는 누적값이 되어 진행률로 표시할 수 없음
					<div className="h-1.5 w-full overflow-hidden rounded-full bg-gray-200">
						<div
							className="h-full rounded-full bg-[#B286FD] transition-all"
							style={{ width: `${spirit?.exp ?? 0}%` }}
						/>
					</div>
					*/}

					{/* 오늘의 성장 포인트: 특성별 경험치가 서버 응답에서 제거됨 (위 todayPoints 참고)
					<div className="flex items-center gap-1.5 rounded-md bg-[#F3E8FF] px-3 py-2">
						<Flame size={14} className="text-[#B286FD]" />
						<span className="text-sm font-medium text-[#6B42E2]">
							오늘의 성장 포인트
						</span>
						<span className="ml-auto text-sm font-bold text-[#6B42E2]">
							+{todayPoints}
						</span>
					</div>
					*/}
				</div>
			</div>
		</Card>
	)
}

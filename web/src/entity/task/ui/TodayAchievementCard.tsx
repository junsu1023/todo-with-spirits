import { Card } from '@/shared/ui/card'

const RADIUS = 70
const STROKE_WIDTH = 14
const SIZE = 180
const CIRCUMFERENCE = 2 * Math.PI * RADIUS
const cx = SIZE / 2
const cy = SIZE / 2

function CircularRing({ percentage }: { percentage: number }) {
  const isFull = percentage >= 100
  // 100% 미만은 round cap이 시작점과 겹치지 않도록 stroke 두께만큼 여유를 둔다
  const filled = isFull
    ? CIRCUMFERENCE
    : Math.min(
        (CIRCUMFERENCE * Math.max(percentage, 0)) / 100,
        CIRCUMFERENCE - STROKE_WIDTH,
      )
  const offset = CIRCUMFERENCE - filled

  return (
    <svg
      width={SIZE}
      height={SIZE}
      viewBox={`0 0 ${SIZE} ${SIZE}`}
      aria-label="오늘의 달성률 원형 차트"
    >
      <title>오늘의 달성률 원형 차트</title>
      <circle
        cx={cx}
        cy={cy}
        r={RADIUS}
        fill="none"
        stroke="var(--stroke-01)"
        strokeWidth={STROKE_WIDTH}
      />
      <circle
        cx={cx}
        cy={cy}
        r={RADIUS}
        fill="none"
        stroke="var(--key-01)"
        strokeWidth={STROKE_WIDTH}
        strokeDasharray={CIRCUMFERENCE}
        strokeDashoffset={offset}
        strokeLinecap={isFull ? 'butt' : 'round'}
        transform={`rotate(-90 ${cx} ${cy})`}
      />
    </svg>
  )
}

interface TodayAchievementCardProps {
  percentage: number
}

export function TodayAchievementCard({
  percentage,
}: TodayAchievementCardProps) {
  return (
    <Card className="flex w-full flex-col items-center gap-4 p-6 ring-stroke-01">
      <span className="text-lg text-pont-02">오늘의 달성률</span>
      <div className="relative">
        <CircularRing percentage={percentage} />
        <div className="absolute inset-0 flex items-center justify-center">
          <span className="text-[28px] font-bold text-pont-01">
            {percentage} %
          </span>
        </div>
      </div>
    </Card>
  )
}

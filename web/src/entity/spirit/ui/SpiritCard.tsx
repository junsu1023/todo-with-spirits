import { cn } from '@/lib/utils'
import sampleSpiritImage from '@/shared/assets/sample-spirit.png'
import heartOffIcon from '@/shared/assets/spirit/heart-off.svg'
import heartOnIcon from '@/shared/assets/spirit/heart-on.svg'
import representativeStarIcon from '@/shared/assets/spirit/representative-star.svg'
import unknownSpiritImage from '@/shared/assets/spirit/unknown-spirit.svg'
import type { Spirit } from '../model/type'

// 하트는 Figma OOW 컴포넌트(love_on·love_off)에서 내보낸 SVG,
// 별·실루엣은 android 도감(feature/bestiary)의 widgetly_* drawable을 SVG로 옮긴 것

const MAX_AFFECTION_LEVEL = 5

// 호감도 단계만큼 채운 하트 5개 (android AffectionHearts와 같음)
export function AffectionHearts({ level }: { level: number }) {
  return (
    <div
      className="flex gap-px"
      role="img"
      aria-label={`호감도 ${level}/${MAX_AFFECTION_LEVEL}`}
    >
      {Array.from({ length: MAX_AFFECTION_LEVEL }, (_, i) => (
        <img
          // biome-ignore lint/suspicious/noArrayIndexKey: 고정된 하트 5칸
          key={i}
          src={i < level ? heartOnIcon : heartOffIcon}
          alt=""
          className="h-2.5 w-2.5"
        />
      ))}
    </div>
  )
}

// 디자인 리뉴얼(Figma OOW 정령 도감): 흰 칸 + 이름 + 호감도 하트, 대표 정령은 왼쪽 위 별
// 보유하지 않은 정령은 실루엣과 ??? 만 보여준다 (android BestiarySpiritCard와 같음)
export function SpiritCard({
  spirit,
  isSelected = false,
  onClick,
}: {
  spirit: Spirit
  isSelected?: boolean
  // 보유한 정령만 누를 수 있다 (대표 정령 선택)
  onClick?: () => void
}) {
  const name = spirit.isOwned
    ? (spirit.spiritName ?? spirit.speciesName)
    : '???'

  return (
    <button
      type="button"
      onClick={onClick}
      disabled={!spirit.isOwned || !onClick}
      aria-pressed={spirit.isOwned ? isSelected : undefined}
      className="group flex flex-col items-center gap-1 disabled:cursor-default"
    >
      <div
        className={cn(
          'relative flex aspect-square w-full items-center justify-center rounded-md border bg-white transition-colors',
          isSelected
            ? 'border-2 border-pont-01'
            : 'border-stroke-01 group-enabled:group-hover:border-pont-grey',
        )}
      >
        {spirit.isOwned ? (
          // 서버 응답이 imageUrl → image.url로 바뀜 (웹용 에셋이 없으면 null → 기본 이미지)
          <img
            src={spirit.image?.url || sampleSpiritImage}
            alt=""
            className="h-3/5 w-3/5 object-contain"
            onError={(e) => {
              e.currentTarget.src = sampleSpiritImage
            }}
          />
        ) : (
          <img src={unknownSpiritImage} alt="" className="h-3/5 w-3/5" />
        )}
        {spirit.isRepresentative && (
          <img
            src={representativeStarIcon}
            alt="대표 정령"
            className="absolute top-1.5 left-1.5 h-4 w-4"
          />
        )}
      </div>

      <span
        className={cn(
          'w-full truncate text-center text-[11px]',
          spirit.isOwned ? 'text-pont-01' : 'text-pont-grey',
        )}
      >
        {name}
      </span>
      {spirit.isOwned && <AffectionHearts level={spirit.affectionLevel ?? 0} />}
    </button>
  )
}

// 정령 단계·경험치(stage, exp)가 정령도감 응답에서 제거됨 (이전 카드의 단계 배지·EXP 바)
// const expPercent = Math.round((spirit.exp / 100) * 100)

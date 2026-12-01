import { cn } from '@/lib/utils'
import doubleHeartImage from '@/shared/assets/spirit/double-heart.png'
import singleHeartImage from '@/shared/assets/spirit/single-heart.png'

// 디자인 리뉴얼(Figma OOW 말풍선, 노드 3165-16343): 기본 말풍선과 하트가 붙은 말풍선
// 글 상자(BubbleBody)와 꼬리(BubbleTail)를 나눠서, 대사가 길어져도 글 상자만 늘어나고 꼬리는 그대로 붙어 있다
// 테두리는 stroke-01. 꼬리는 글 상자 아래 테두리를 1px 덮어 둘이 이어진 선처럼 보이게 한다

// 꼬리: 위가 넓고 아래로 가늘어지며 끝이 살짝 오른쪽으로 기운 삼각형
// 흰 면이 글 상자 아래 테두리 1px을 덮고, 양옆 빗변에만 테두리를 그린다 (위쪽 변은 열어 둔다)
const TAIL_SIDES = 'M0.5 0L7.3 23.2C7.4 23.9 8.3 23.9 8.4 23.2L11.5 0'

function BubbleTail() {
  return (
    <svg
      aria-hidden="true"
      viewBox="0 0 12 24"
      className="absolute top-full left-[40%] -mt-px h-6 w-3 overflow-visible"
    >
      <path d={`${TAIL_SIDES}Z`} className="fill-white" />
      <path
        d={TAIL_SIDES}
        fill="none"
        className="stroke-stroke-01"
        strokeWidth="1"
        strokeLinejoin="round"
      />
    </svg>
  )
}

function BubbleBody({ text }: { text: string }) {
  return (
    <p className="rounded-[10px] border border-stroke-01 bg-white px-4 py-2 text-center text-sm leading-snug break-keep text-pont-01">
      {text}
    </p>
  )
}

interface SpeechBubbleProps {
  text: string
  // true면 왼쪽 위에 하트 두 개, 오른쪽 아래 모서리에 하트 하나가 붙는다
  isLike?: boolean
  className?: string
}

export function SpeechBubble({
  text,
  isLike = false,
  className,
}: SpeechBubbleProps) {
  return (
    // 꼬리 높이(h-6)만큼 아래 여백을 둬서 다음 요소와 겹치지 않게 한다
    <div className={cn('relative mb-6 w-fit max-w-full', className)}>
      <div className="relative">
        <BubbleBody text={text} />
        <BubbleTail />
      </div>
      {isLike && (
        <>
          {/* 하트 PNG는 원본 크기(1배) 그대로 쓴다 */}
          <img
            src={doubleHeartImage}
            alt=""
            className="absolute -top-3 -left-1.5 h-[22px] w-[30px]"
          />
          <img
            src={singleHeartImage}
            alt=""
            className="absolute -right-1 bottom-0 h-3 w-3.5"
          />
        </>
      )}
    </div>
  )
}

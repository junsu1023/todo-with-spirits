import { useState } from 'react'

// 오늘 화면 정령 말풍선 대사 (임시)
// todo: 대사 기획(상황별 대사·하트 조건)이 정해지면 서버 값이나 정해진 규칙으로 바꾸기
const SPEECH_LINES: ((name: string) => string)[] = [
  () => '벌써 절반 왔어요!',
  (name) => `${name}랑 조금 더 힘내봐요`,
  () => '오늘도 와줘서 고마워요',
  () => '천천히 하나씩 해봐요',
  () => '같이 있으니까 든든해요',
  () => '잠깐 쉬어가도 괜찮아요',
]

// 0 이상 max 미만의 정수
const randomInt = (max: number) => Math.floor(Math.random() * max)

// 대사와 하트 여부를 무작위로 하나 고른다
// 대사는 목록 길이 안에서 바로 뽑고(나머지 연산보다 고르게 나온다), 하트는 뽑은 수가 짝수일 때 붙인다
// 다시 뽑을 때는 직전 대사와 겹치지 않게 한다 (누를 때마다 말이 바뀌는 느낌)
function pickSpeechLine(prevIndex?: number) {
  let lineIndex = randomInt(SPEECH_LINES.length)
  if (SPEECH_LINES.length > 1) {
    while (lineIndex === prevIndex) lineIndex = randomInt(SPEECH_LINES.length)
  }
  return { lineIndex, isLike: randomInt(100) % 2 === 0 }
}

// 화면에 들어올 때 한 번 뽑고, reroll로 다시 뽑는다 (다시 그려질 때마다 바뀌지는 않는다)
// 정령 이름은 나중에 불러와질 수 있어서, 뽑은 번호만 기억하고 문구는 그릴 때마다 만든다
export function useSpeechLine(name: string) {
  const [{ lineIndex, isLike }, setPicked] = useState(() => pickSpeechLine())
  const reroll = () => setPicked((prev) => pickSpeechLine(prev.lineIndex))
  return {
    text: SPEECH_LINES[lineIndex](name),
    isLike,
    // 뽑을 때마다 바뀌는 값 (말풍선 등장 애니메이션을 다시 재생하는 key로 쓴다)
    key: `${lineIndex}-${isLike}`,
    reroll,
  }
}

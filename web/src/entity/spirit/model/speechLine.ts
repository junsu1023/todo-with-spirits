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

export interface SpeechLine {
  text: string
  // 하트가 붙은 말풍선인지
  isLike: boolean
}

// 0 이상 max 미만의 정수
const randomInt = (max: number) => Math.floor(Math.random() * max)

// 대사와 하트 여부를 무작위로 하나 고른다
// 대사는 목록 길이 안에서 바로 뽑고(나머지 연산보다 고르게 나온다), 하트는 뽑은 수가 짝수일 때 붙인다
function pickSpeechLine() {
  return {
    lineIndex: randomInt(SPEECH_LINES.length),
    isLike: randomInt(100) % 2 === 0,
  }
}

// 화면에 들어올 때 한 번만 뽑는다 (다시 그려질 때마다 대사가 바뀌지 않도록)
// 정령 이름은 나중에 불러와질 수 있어서, 뽑은 번호만 기억하고 문구는 그릴 때마다 만든다
export function useSpeechLine(name: string): SpeechLine {
  const [{ lineIndex, isLike }] = useState(pickSpeechLine)
  return { text: SPEECH_LINES[lineIndex](name), isLike }
}

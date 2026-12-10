import { toast } from 'sonner'

// 아직 준비 중인 기능을 눌렀을 때 띄우는 안내
// 같은 기능을 여러 번 눌러도 안내가 쌓이지 않도록 기능마다 같은 id를 쓴다
export function notifyComingSoon(feature: string, message: string) {
  toast.info(message, { id: `coming-soon-${feature}` })
}

export const FOREST_COMING_SOON_MESSAGE =
  '숲은 아직 준비 중이에요. 조금만 기다려주세요!'
